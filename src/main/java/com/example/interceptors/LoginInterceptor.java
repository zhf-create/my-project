package com.example.interceptors;

import com.example.util.JwtUtil;
import com.example.util.RedisService;
import com.example.util.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisService redisService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 处理 OPTIONS 预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        // System.out.println("========== 拦截器开始 ==========");

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.isEmpty()) {
            System.out.println("❌ token为空");
            response.setStatus(401);
            return false;
        }

        String token = authHeader;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            Map<String, Object> claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("id");
            // 注意：JwtUtil 中存储的是 Integer，取出后转为 long
            Long tokenVersion = ((Integer) claims.get("version")).longValue();

            try {
                String versionKey = "user:version:" + userId;
                String currentVersionStr = redisService.get(versionKey);
                if (currentVersionStr != null) {
                    long currentVersion = Long.parseLong(currentVersionStr);
                    if (currentVersion != tokenVersion) {
                        // 版本不一致，说明密码已修改，token 失效
                        response.setStatus(401);
                        return false;
                    }
                }
                // Redis 不可用或无版本号时，跳过版本校验
            } catch (Exception e) {
                System.out.println("Redis 不可用，跳过版本校验: " + e.getMessage());
            }

            // 校验通过，存入 ThreadLocal
            ThreadLocalUtil.set(claims);
            return true;
        } catch (Exception e) {
            System.out.println("❌ token验证失败: " + e.getMessage());
            response.setStatus(401);
            return false;
        }
    }

    // 请求结束后移除 ThreadLocal 中的数据（防止内存泄漏）
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtil.remove();
    }
}