package com.globalfashion.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类
 * 
 * @author GlobalFashion
 */
public class SecurityUtils {
    
    /**
     * 获取当前用户ID
     * 这里简化处理，实际应该从Spring Security的Authentication中获取
     */
    public static Long getCurrentUserId() {
        // 临时返回固定值，正式环境需要集成用户认证系统
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            // 这里应该从JWT Token或者UserDetails中获取用户ID
            // 临时返回固定值
            return 1L;
        }
        return null;
    }
    
    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }
    
    /**
     * 检查用户是否已认证
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
}