package com.caorulin.aicodehelper.service;

import com.caorulin.aicodehelper.entity.User;
import com.caorulin.aicodehelper.repository.UserRepository;
import com.caorulin.aicodehelper.util.JwtUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 用户服务
 */
@Slf4j
@Service
public class UserService {

    @Resource
    private UserRepository userRepository;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private TokenService tokenService;  // 新增：Token 管理服务

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     */
    @Transactional
    public User register(String username, String email, String password) {
        // 检查用户名是否存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否存在
        if (email != null && !email.trim().isEmpty() && userRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被使用");
        }

        // 创建用户
        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .nickname(username) // 默认昵称为用户名
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("✅ 用户注册成功 - username: {}, userId: {}", username, user.getId());

        return user;
    }

    /**
     * 用户登录
     */
    public Map<String, Object> login(String username, String password) {
        // 查找用户
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }

        User user = userOptional.get();

        // 检查用户是否启用
        if (!user.getEnabled()) {
            throw new RuntimeException("用户已被禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("密码错误");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        // 保存 Token 到 Redis（可选功能）
        tokenService.saveToken(user.getId(), token);

        // 返回用户信息和 Token
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", userToMap(user));

        log.info("✅ 用户登录成功 - username: {}, token 已保存到 Redis", username);

        return result;
    }

    /**
     * 获取当前用户信息
     */
    public User getCurrentUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("原密码错误");
        }

        // 更新密码
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // 删除 Redis 中的 Token，强制重新登录
        tokenService.deleteToken(userId);

        log.info("✅ 用户密码修改成功 - userId: {}", userId);
    }

    /**
     * 将 User 转换为 Map（去除敏感信息）
     */
    private Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        map.put("nickname", user.getNickname());
        map.put("avatarUrl", user.getAvatarUrl());
        map.put("enabled", user.getEnabled());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}
