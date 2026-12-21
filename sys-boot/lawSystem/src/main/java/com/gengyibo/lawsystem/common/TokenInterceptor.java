package com.gengyibo.lawsystem.common;

import com.gengyibo.lawsystem.utils.JwtUtils;
import com.gengyibo.lawsystem.utils.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1. 获取请求url。
        String url = request.getRequestURL().toString();
        log.info("收到请求: {}", url);

        //2. 判断请求url中是否包含login，如果包含，说明是登录操作，放行。
        if(url.contains("login")){ //登录请求
            log.info("登录请求 , 直接放行");
            return true;
        }

        //3. 获取请求头中的令牌（token）。
        String jwt = request.getHeader("token");

        //4. 判断令牌是否存在，如果不存在，返回错误结果（未登录）。
        if(!StringUtils.hasLength(jwt)){ //jwt为空
            log.info("获取到jwt令牌为空, 返回错误结果");
            response.setStatus(401);
            return false;
        }

        //5. 解析token，如果解析失败，返回错误结果（未登录）。
        // 5. 解析 token，提取用户信息
        Claims claims = JwtUtils.parseJWT(jwt);
        Long userId = claims.get("id", Long.class);
        Long lawyerId = claims.get("lawyerId", Long.class);

        // 6. 存入 ThreadLocal
        UserContext.setUserId(userId);
        if (lawyerId != null) {
            UserContext.setLawyerId(lawyerId);
        }

        log.info("用户登录态已设置，userId: {}", userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 7. 请求结束后清理，防止内存泄漏
        UserContext.clear();
        log.debug("用户上下文已清理");
    }
}
