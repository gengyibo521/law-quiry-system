package com.gengyibo.lawsystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class WebsocketConfig {



    @Value("${spring.main.web-application-type}")
    private String webApplicationType;

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        // 只在Web环境中创建ServerEndpointExporter
        if ("servlet".equals(webApplicationType) || "reactive".equals(webApplicationType)) {
            return new ServerEndpointExporter();
        }
        return null;
    }
}
