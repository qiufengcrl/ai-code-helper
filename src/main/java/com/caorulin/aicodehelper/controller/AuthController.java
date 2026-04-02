package com.caorulin.aicodehelper.controller;

import com.caorulin.aicodehelper.service.TokenService;
import com.caorulin.aicodehelper.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource
    private UserService userService;

    @Resource
    private TokenService tokenService;  // 新增：Token 管理服务

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String email = request.get("email");
        String password = request.get("password");

        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return errorResponse("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            return errorResponse("密码长度至少为 6 位");
        }

        try {
            var user = userService.register(username.trim(), email, password);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("user", user);
            return result;
        } catch (Exception e) {
            log.error("注册失败：{}", e.getMessage());
            return errorResponse("注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return errorResponse("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return errorResponse("密码不能为空");
        }

        try {
            Map<String, Object> result = userService.login(username.trim(), password);
            result.put("success", true);
            result.put("message", "登录成功");
            return result;
        } catch (Exception e) {
            log.error("登录失败：{}", e.getMessage());
            return errorResponse("登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        
        log.info("===========================================");
        log.info("【AuthController】获取当前用户信息");
        log.info("Request Attribute - userId: {}", userId);
        log.info("Request Attribute - username: {}", username);
        log.info("Authorization Header: {}", request.getHeader("Authorization"));
        log.info("===========================================");

        if (userId == null) {
            log.warn("⚠️ userId 为 null，可能是 JWT 过滤器未执行或未设置 attribute");
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "未登录");
            result.put("code", 401);
            return result;
        }

        try {
            log.info("✅ userId 获取成功：{}, username: {}", userId, username);
            var user = userService.getCurrentUser(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", user);
            return result;
        } catch (Exception e) {
            log.error("获取用户信息失败：{}", e.getMessage());
            return errorResponse("获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String authorizationHeader = request.getHeader("Authorization");

        if (userId != null && authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            // 从 Redis 删除 Token
            tokenService.deleteToken(userId);
            // 或者将 Token 加入黑名单（如果 Token 还未过期）
            // tokenService.addToBlacklist(token, jwtUtil.getTokenExpiration(token));
            log.info("用户退出登录 - userId: {}", userId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "退出登录成功");
        return result;
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Map<String, Object> changePassword(
            HttpServletRequest request,
            @RequestBody Map<String, String> passwordRequest) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return errorResponse("未登录");
        }

        String oldPassword = passwordRequest.get("oldPassword");
        String newPassword = passwordRequest.get("newPassword");
        String confirmPassword = passwordRequest.get("confirmPassword");

        // 参数校验
        if (oldPassword == null || oldPassword.isEmpty()) {
            return errorResponse("原密码不能为空");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return errorResponse("新密码长度至少为 6 位");
        }
        if (!newPassword.equals(confirmPassword)) {
            return errorResponse("两次输入的新密码不一致");
        }

        try {
            userService.changePassword(userId, oldPassword, newPassword);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "密码修改成功，请重新登录");
            return result;
        } catch (Exception e) {
            log.error("修改密码失败：{}", e.getMessage());
            return errorResponse("修改密码失败：" + e.getMessage());
        }
    }

    /**
     * 统一错误响应
     */
    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return result;
    }
}
