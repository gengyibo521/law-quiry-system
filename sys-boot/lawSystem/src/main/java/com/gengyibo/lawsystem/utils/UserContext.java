package com.gengyibo.lawsystem.utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserContext {
    
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> LAWYER_ID = new ThreadLocal<>();
    
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }
    
    public static Long getUserId() {
        return USER_ID.get();
    }
    
    public static void setLawyerId(Long lawyerId) {
        LAWYER_ID.set(lawyerId);
    }
    
    public static Long getLawyerId() {
        return LAWYER_ID.get();
    }
    
    public static void clear() {
        USER_ID.remove();
        LAWYER_ID.remove();
    }
}
