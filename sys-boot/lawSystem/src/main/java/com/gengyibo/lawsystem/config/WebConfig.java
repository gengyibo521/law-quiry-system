package com.gengyibo.lawsystem.config;

import com.gengyibo.lawsystem.common.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    //拦截器对象
    @Autowired
    private TokenInterceptor tokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
       //注册自定义拦截器对象
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/v1/login",           // 登录接口
                        "/api/v1/sendSmsCode",     // 发送验证码接口（新增）
                        "/api/v1/register",        // 用户注册接口（新增）
                        "/doc.html",               // Knife4j 主页面
                        "/swagger-ui/**",          // Swagger UI 静态资源
                        "/swagger-resources/**",   // Swagger 资源配置
                        "/v3/api-docs/**",         // OpenAPI 3.0 文档 JSON
                        "/webjars/**",             // Webjars 静态资源（CSS、JS 等）
                        "/favicon.ico",            // 网站图标
                        "/api/v1/lawyerCase/list",         // 律师案例列表接口
                        "/api/v1/lawyer/list",             // 律师列表接口
                        "/api/v1/lawyer/{id}",             // 律师详情接口
                        "/api/v1/user/{id}",                // 用户详情接口
//                        "/api/v1/ai/chat",                  // 人工智能聊天接口
                        "/api/v1/ai/text-to-speech"         // 人工智能语音合成接口
                );
    }
}
