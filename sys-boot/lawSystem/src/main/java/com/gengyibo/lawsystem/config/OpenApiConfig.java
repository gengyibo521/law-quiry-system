package com.gengyibo.lawsystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("法律咨询系统 API 文档")
                        .version("1.0.0")
                        .description("提供律师查询、在线咨询等功能")
                        .contact(new Contact()
                                .name("GengYibo")
                                .email("demo@example.com")));
    }
}
