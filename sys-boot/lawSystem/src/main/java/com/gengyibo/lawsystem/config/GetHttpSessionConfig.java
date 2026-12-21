package com.gengyibo.lawsystem.config;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 获取 HTTP Session 的配置类
 * 作用：在 WebSocket 握手时，将 HTTP Session 传递到 WebSocket 中
 */
@Slf4j
public class GetHttpSessionConfig extends ServerEndpointConfig.Configurator {

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        try {
            // 方式 1：从 URL 参数中获取 token
            String token = extractTokenFromUri(request.getRequestURI());

            if (token != null && !token.isEmpty()) {
                // 将 token 存储到用户属性集合中
                sec.getUserProperties().put("jwt_token", token);
                log.debug("WebSocket 握手成功，已从 URL 参数获取 token");
            }
        }catch (Exception e){
            log.error("获取 HTTP Session 失败", e);
        }
    }

    /**
     * 从 URI 中提取 token 参数
     */
    private String extractTokenFromUri(URI uri) {
        String query = uri.getQuery();
        if (query == null || query.isEmpty()) {
            return null;
        }

        Map<String, String> params = new HashMap<>();
        for (String param : query.split("&")) {
            String[] parts = param.split("=", 2);
            if (parts.length == 2) {
                params.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }

        return params.get("token");
    }
}
