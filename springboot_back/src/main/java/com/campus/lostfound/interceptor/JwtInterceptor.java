package com.campus.lostfound.interceptor;

import com.campus.lostfound.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 拦截器，从 Authorization 头提取 token，校验后将 userId 和 roles 放入 request attribute
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        // 公开接口：GET 请求的失物招领列表、详情和首页统计无需登录
        if ("GET".equalsIgnoreCase(method)) {
            if (requestPath.startsWith("/api/items") ||
                requestPath.equals("/api/dashboard/summary") ||
                requestPath.equals("/api/dashboard/latest-items") ||
                requestPath.equals("/api/dashboard/trend")) {
                return true;
            }
        }

        // 从请求头中获取 token
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("请求缺少有效的 Authorization 头");
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或token已过期\",\"data\":null}");
            return false;
        }

        String token = authHeader.substring(7);

        // 验证 token
        if (!jwtUtil.validateToken(token)) {
            log.warn("无效的 token");
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或token已过期\",\"data\":null}");
            return false;
        }

        // 从 token 中提取 userId 和 roles
        Long userId = jwtUtil.getUserIdFromToken(token);
        String roles = jwtUtil.getRolesFromToken(token);

        // 将 userId 和 roles 放入 request attribute 中，供后续处理使用
        request.setAttribute("userId", userId);
        request.setAttribute("roles", roles);

        return true;
    }

}
