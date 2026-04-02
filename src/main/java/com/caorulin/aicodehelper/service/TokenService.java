package com.caorulin.aicodehelper.service;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Token 管理服务
 * 用于存储和验证 JWT Token（实现 Token 黑名单等功能）
 */
@Slf4j
@Service
public class TokenService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_PREFIX = "token:";
    private static final long TOKEN_EXPIRE_HOURS = 24;

    /**
     * 保存 Token 到 Redis
     * @param userId 用户 ID
     * @param token JWT Token
     */
    public void saveToken(Long userId, String token) {
        String key = TOKEN_PREFIX + userId;
        redisTemplate.opsForValue().set(key, token, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        log.debug("保存用户 Token - userId: {}, token: {}", userId, token.substring(0, 20) + "...");
    }

    /**
     * 获取用户的 Token
     * @param userId 用户 ID
     * @return Token
     */
    public String getToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        return (String) redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除 Token（用于退出登录）
     * @param userId 用户 ID
     */
    public void deleteToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("删除用户 Token - userId: {}", userId);
    }

    /**
     * 验证 Token 是否在白名单中
     * @param userId 用户 ID
     * @param token JWT Token
     * @return true=有效，false=无效
     */
    public boolean validateToken(Long userId, String token) {
        String storedToken = getToken(userId);
        if (storedToken == null) {
            log.debug("Token 不存在 - userId: {}", userId);
            return false;
        }
        
        boolean isValid = storedToken.equals(token);
        if (!isValid) {
            log.debug("Token 不匹配 - userId: {}", userId);
        }
        return isValid;
    }

    /**
     * 将 Token 加入黑名单（用于退出登录但 Token 未过期的情况）
     * @param token JWT Token
     * @param expireTime 过期时间（秒）
     */
    public void addToBlacklist(String token, long expireTime) {
        String key = "blacklist:" + token;
        redisTemplate.opsForValue().set(key, "1", expireTime, TimeUnit.SECONDS);
        log.debug("Token 已加入黑名单");
    }

    /**
     * 检查 Token 是否在黑名单中
     * @param token JWT Token
     * @return true=在黑名单中，false=不在黑名单中
     */
    public boolean isBlacklisted(String token) {
        String key = "blacklist:" + token;
        return redisTemplate.hasKey(key);
    }
}
