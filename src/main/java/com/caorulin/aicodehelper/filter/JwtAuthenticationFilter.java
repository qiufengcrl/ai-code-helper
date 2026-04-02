package com.caorulin.aicodehelper.filter;

import com.caorulin.aicodehelper.service.TokenService;
import com.caorulin.aicodehelper.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 * 注意：通过 SecurityConfig 中的 @Bean 方法创建，不使用 @Component 避免重复注册
 */
@Slf4j
// @Component  // 已禁用，避免重复注册
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final TokenService tokenService;  // 新增：Token 管理服务

    public JwtAuthenticationFilter(JwtUtil jwtUtil, TokenService tokenService) {
        this.jwtUtil = jwtUtil;
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 获取请求路径和方法
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
                
        log.info("【JWT 过滤器】收到请求 - Method: {}, URI: {}", method, requestURI);

        // 放行公开接口（登录、注册等）
        if (requestURI.startsWith("/api/auth/login") ||
            requestURI.startsWith("/api/auth/register")) {
            log.debug("公开接口，直接放行");
            filterChain.doFilter(request, response);
            return;
        }

        // 获取 Authorization header（或从 URL 参数中获取，用于 SSE）
        String authorizationHeader = request.getHeader("Authorization");

        // 如果 header 中没有，尝试从 URL 参数获取（SSE 场景）
        if (authorizationHeader == null) {
            // 方式 1：从 URL 参数获取 token
            String tokenParam = request.getParameter("token");
            if (tokenParam != null) {
                authorizationHeader = "Bearer " + tokenParam;
            }
        }

        // 检查是否携带 Token
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.warn("未携带 Token，拒绝访问 - URI: {}", requestURI);
            filterChain.doFilter(request, response);  // 继续过滤链，让 Spring Security 处理 401
            return;
        }

        // 提取 Token
        String token = authorizationHeader.substring(7);

        // 验证 JWT Token 签名和有效期
        if (!jwtUtil.validateToken(token)) {
            log.warn("JWT Token 无效或已过期 - URI: {}", requestURI);
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);  // 继续过滤链，让 Spring Security 处理 401
            return;
        }

        // 从 Token 中获取用户 ID
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);

        // 验证 Redis 中的 Token（单点登录关键）
        if (!tokenService.validateToken(userId, token)) {
            log.warn("Redis 中 Token 不存在或不匹配，可能是其他设备登录 - userId: {}", userId);
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);  // 继续过滤链，让 Spring Security 处理 401
            return;
        }

        // 将用户信息存入 request attribute，供后续使用
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);

        // 设置 Spring Security 上下文（重要！）
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
                
        log.info("✅ JWT 认证成功 - userId: {}, username: {}", userId, username);

        filterChain.doFilter(request, response);
    }
}
