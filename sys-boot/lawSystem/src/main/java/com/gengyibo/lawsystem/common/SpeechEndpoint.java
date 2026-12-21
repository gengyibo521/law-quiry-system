package com.gengyibo.lawsystem.common;

import com.gengyibo.lawsystem.AiService.SpeechToTextService;
import com.gengyibo.lawsystem.config.GetHttpSessionConfig;
import com.gengyibo.lawsystem.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint(value = "/ws/speech", configurator = GetHttpSessionConfig.class)
@Component
public class SpeechEndpoint {


    private static final Map<Long, Session> userSessions = new ConcurrentHashMap<>();
    private static final Map<Long, SpeechToTextService> userSpeechServices = new ConcurrentHashMap<>();
    private String jwtToken;
    private static SpeechToTextService speechToTextService;

    @Autowired
    public void setSpeechToTextService(SpeechToTextService service) {
        speechToTextService = service;
    }

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            int reconnectAttempts = 0;
            final int MAX_RECONNECT_ATTEMPTS = 10;
            // 尝试获取token，最多重试10次，判断当前用户是否登录，未登录则拒绝连接
            while (reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
                this.jwtToken = (String) config.getUserProperties().get("jwt_token");
                if (this.jwtToken != null && !this.jwtToken.isEmpty()) {
                    break; // 成功获取到token，退出循环
                }
                
                reconnectAttempts++;
                log.warn("WebSocket 连接缺少 token 参数，尝试重连 {}/{}", reconnectAttempts, MAX_RECONNECT_ATTEMPTS);
                
                // 短暂延迟后重试
                try {
                    Thread.sleep(100); // 100毫秒延迟
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            // 检查是否成功获取到token
            if (this.jwtToken == null || this.jwtToken.isEmpty()) {
                log.error("WebSocket 连接缺少 token 参数，已尝试重连 {} 次，连接被拒绝", MAX_RECONNECT_ATTEMPTS);
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "未认证"));
                return;
            }

            Long userId = null;
            try {
                Claims claims = JwtUtils.parseJWT(this.jwtToken);
                userId = claims.get("id", Long.class);
            } catch (Exception e) {
                log.error("JWT 解析失败", e);
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "无效的 token"));
                return;
            }

            if (userId == null) {
                log.error("无法从 token 中获取用户 ID");
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "未认证"));
                return;
            }

            userSessions.put(userId, session);
            log.info("语音识别WebSocket连接打开: userId={}", userId);
        } catch (Exception e) {
            log.error("WebSocket 连接建立失败", e);
            try {
                session.close();
            } catch (Exception ex) {
                log.error("关闭连接失败", ex);
            }
        }
    }

    // 原有文本消息处理（完全不动）
    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            Long userId = getCurrentUserId();
            if (userId == null) {
                log.error("发送消息用户未认证");
                return;
            }
            log.info("收到消息: userId={}, message={}", userId, message);

            if (message.startsWith("START_RECORD")) {
                startSpeechRecognition(userId);
            } else if (message.startsWith("STOP_RECORD")) {
                stopSpeechRecognition(userId);
            }
        } catch (Exception e) {
            log.error("处理消息失败", e);
        }
    }

    // ====================== 【只加这一个方法：接收二进制音频】 ======================
    @OnMessage
    public void onBinary(ByteBuffer audioBuffer, Session session) {
        try {
            Long userId = getCurrentUserId();
            if (userId == null) return;

            SpeechToTextService service = userSpeechServices.get(userId);
            if (service != null) {
                byte[] data = new byte[audioBuffer.remaining()];
                audioBuffer.get(data);
                service.processAudioData(data);
            }
        } catch (Exception e) {
            log.error("处理音频数据失败", e);
        }
    }
    // ===========================================================================

    private Long getCurrentUserId() {
        if (this.jwtToken != null && !this.jwtToken.isEmpty()) {
            try {
                Claims claims = JwtUtils.parseJWT(this.jwtToken);
                return claims.get("id", Long.class);
            } catch (Exception e) {
                log.warn("解析 JWT 失败", e);
            }
        }
        return null;
    }

    private void sendMessage(Long userId, String message) {
        Session session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                log.error("发送消息失败: userId={}, error={}", userId, e.getMessage());
            }
        }
    }

    private void startSpeechRecognition(Long userId) {
        try {
            // 修复：从Spring获取，不要new
            SpeechToTextService service = speechToTextService;
            userSpeechServices.put(userId, service);

            service.startRecognition(userId.toString(), text -> {
                sendMessage(userId, "RECOGNIZED_TEXT:" + text);
            });
            sendMessage(userId, "RECORDING_STARTED");
        } catch (Exception e) {
            log.error("开始语音识别失败: userId={}, error={}", userId, e.getMessage());
            sendMessage(userId, "ERROR:开始语音识别失败");
        }
    }

    private void stopSpeechRecognition(Long userId) {
        SpeechToTextService service = userSpeechServices.remove(userId);
        if (service != null) {
            service.stopRecognition();
            sendMessage(userId, "RECORDING_STOPPED");
        }
    }

    @OnClose
    public void onClose(Session session) {
        try {
            Long userId = getCurrentUserId();
            if (userId != null) {
                stopSpeechRecognition(userId);
                userSessions.remove(userId);
                log.info("语音识别WebSocket连接关闭: userId={}", userId);
            }
        } catch (Exception e) {
            log.error("关闭连接时出错", e);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket 错误：{}", error.getMessage(), error);
        onClose(session);
    }
}
