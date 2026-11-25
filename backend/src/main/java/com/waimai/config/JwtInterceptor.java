package com.waimai.config;

import com.waimai.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT Token 拦截器
 * 对需要认证的接口进行 Token 校验
 * 对 /api/wx/** 路径，Token 存在时提取用户信息但不强制要求
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        String token = request.getHeader("Authorization");

        // 处理 Bearer 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 微信小程序接口：Token 存在则提取用户信息，不存在也放行
        if (uri.contains("/wx/")) {
            if (token != null && !token.isEmpty()) {
                try {
                    if (jwtUtils.validateToken(token)) {
                        if (jwtUtils.isWxToken(token)) {
                            request.setAttribute("wxUserId", jwtUtils.getWxUserId(token));
                        } else {
                            request.setAttribute("userId", jwtUtils.getUserId(token));
                            request.setAttribute("roleId", jwtUtils.getRoleId(token));
                        }
                    }
                } catch (Exception e) {
                    log.warn("微信接口Token解析失败：{}", e.getMessage());
                }
            }
            return true;
        }

        // 后台管理接口：必须携带有效 Token
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或Token已过期\"}");
            return false;
        }

        try {
            if (!jwtUtils.validateToken(token)) {
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"Token已过期，请重新登录\"}");
                return false;
            }
            // 将用户信息存入请求属性，方便后续获取
            request.setAttribute("userId", jwtUtils.getUserId(token));
            request.setAttribute("username", jwtUtils.getUsername(token));
            request.setAttribute("roleId", jwtUtils.getRoleId(token));
            return true;
        } catch (Exception e) {
            log.error("Token验证失败：{}", e.getMessage());
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"Token无效，请重新登录\"}");
            return false;
        }
    }
}
