package com.gengyibo.lawsystem.common;

import com.alibaba.fastjson.JSON;
import com.gengyibo.lawsystem.config.GetHttpSessionConfig;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import com.gengyibo.lawsystem.entity.ws.Message;
import com.gengyibo.lawsystem.mapper.UserMapper;
import com.gengyibo.lawsystem.utils.JwtUtils;
import com.gengyibo.lawsystem.utils.MessageUtils;
import com.gengyibo.lawsystem.utils.SpringBeanUtil;
import io.jsonwebtoken.Claims;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint(value = "/chat", configurator = GetHttpSessionConfig.class)
@Component
public class ChatEndpoint {

    //保存在线的用户。ConcurrentHashMap 线程安全的集合
    //key: 用户 ID, value: Session 对象
    private static final Map<Long, Session> onlineUserSessions = new ConcurrentHashMap<>();

    // key: 用户 ID, value: 用户信息
    private static final Map<Long, SysUserInfo> onlineUserInfos = new ConcurrentHashMap<>();

    // 存储当前连接的 token（用于后续解析）
    private String jwtToken;

    // 使用静态方式获取 UserMapper
    private static UserMapper userMapper;

    /**
     * 建立 websocket 连接后，被调用
     * @param session
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            // 初始化 userMapper（如果还未初始化）
            if (userMapper == null) {
                userMapper = SpringBeanUtil.getBean(UserMapper.class);
                log.info("UserMapper 已初始化");
            }
            // 从配置类获取 token（可能来自 URL 参数或 HttpSession）
            this.jwtToken = (String) config.getUserProperties().get("jwt_token");
            if (this.jwtToken == null || this.jwtToken.isEmpty()) {
                log.error("WebSocket 连接缺少 token 参数");
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "未认证"));
                return;
            }
            // 解析 JWT 获取用户 ID
            Long currentUserId = null;
            try {
                Claims claims = JwtUtils.parseJWT(this.jwtToken);
                currentUserId = claims.get("id", Long.class);
            } catch (Exception e) {
                log.error("JWT 解析失败", e);
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "无效的 token"));
                return;
            }

            if (currentUserId == null) {
                log.error("无法从 token 中获取用户 ID");
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "未认证"));
                return;
            }

            // 查询用户详细信息
            SysUserInfo userInfo = userMapper.getUserInfoById(currentUserId);
            if (userInfo == null) {
                log.error("用户不存在，ID: {}", currentUserId);
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "用户不存在"));
                return;
            }

            // 保存用户 session 和信息
            onlineUserSessions.put(currentUserId, session);
            onlineUserInfos.put(currentUserId, userInfo);

            log.info("用户上线：userId={}, name={}", userInfo.getId(), userInfo.getName());

            // 广播消息，通知所有在线用户
            String message = MessageUtils.getMessage(true, null, getOnlineUserInfos());
            broadcastAllUsers(message);

        } catch (Exception e) {
            log.error("WebSocket 连接建立失败", e);
            try {
                session.close();
            } catch (Exception ex) {
                log.error("关闭连接失败", ex);
            }
        }
    }

    /**
     * 获取在线用户名称列表
     */
    /**
     * 用户信息类，用于返回给前端
     */
    @Data
    public static class UserInfo {
        private String name;
        private Long id;
        private String avatar;

        public UserInfo(String name, Long id, String avatar) {
            this.name = name;
            this.id = id;
            this.avatar = avatar != null ? avatar : "";
        }
    }

    /**
     * 获取在线用户信息列表
     * @return 格式：[{"name": "张三", "id": 1, "avatar": "头像URL"}]
     */
    public List<UserInfo> getOnlineUserInfos() {
        return onlineUserInfos.entrySet().stream()
                .map(entry -> {
                    SysUserInfo user = entry.getValue();
                    return new UserInfo(user.getName(), user.getId(), user.getAvatar());
                })
                .collect(java.util.stream.Collectors.toList());
    }


    //广播消息的具体逻辑
    private void broadcastAllUsers(String message) {
        onlineUserSessions.forEach((userId, session) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                log.error("发送消息给用户 {} 失败", userId, e);
            }
        });
    }

    /**
     * 浏览器发送消息到服务端，该方法被调用。也就是私聊
     *
     * 张三  -->  李四
     * @param message
    ### 客户端 → 服务端消息格式
    ```json
    {"userId":"123","message":"你好"}

    ### 服务端 → 客户端消息格式
    1.  **系统消息格式**
    ```json
    {"system":true,"fromName":null,"message":["李四,1","王五,2"]}
    ```
    2.  **推送给某一个用户的消息格式**
    ```json
    {"system":false,"fromName":"张三","message":"你好"}
     */

    @OnMessage
    public void onMessage(String message) {
        try {
            //获取当前用户 ID
            Long fromUserId = getCurrentUserId();
            if (fromUserId == null) {
                log.error("发送消息用户未认证");
                return;
            }
            Message msg = JSON.parseObject(message, Message.class);
            //获取 消息接收方的用户名
            Long toId = msg.getUserId();
            String messageTemp = msg.getMessage();


            //获取消息接收方用户对象的 session 对象
            Session session = onlineUserSessions.get(toId);
            if (session == null || !session.isOpen()) {
                log.warn("用户 {} 不在线", toId);
                return;
            }

            // 获取发送者信息
            SysUserInfo fromUser = onlineUserInfos.get(fromUserId);
            String fromUserName = fromUser != null ? fromUser.getName() : "未知用户";

            String msg1 = MessageUtils.getMessage(false, fromUserName, messageTemp);
            // 发送消息
            session.getBasicRemote().sendText(msg1);

            log.info("私聊消息：{} -> {}: {}", fromUserName, toId, messageTemp);

        } catch (Exception e) {
            log.error("处理消息失败", e);
        }
    }

    /**
     * 断开 websocket 连接时被调用
     * @param session
     */
    @OnClose
    public void onClose(Session session) {
        try {
            //获取当前用户 ID
            Long userId = getCurrentUserId();
            if (userId != null) {
                //1,从在线列表中删除当前用户
                onlineUserSessions.remove(userId);
                onlineUserInfos.remove(userId);

                log.info("用户下线：userId={}", userId);

                //2,通知其他所有的用户，当前用户下线了
                String message = MessageUtils.getMessage(true, null, getOnlineUserInfos());
                broadcastAllUsers(message);
            }
        } catch (Exception e) {
            log.error("关闭连接时出错", e);
        }
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket 错误：{}", error.getMessage(), error);
        onClose(session);
    }

    /**
     * 获取当前用户 ID（从存储的 token 解析）
     */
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

}
