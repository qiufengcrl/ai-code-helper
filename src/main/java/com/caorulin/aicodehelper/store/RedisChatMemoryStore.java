package com.caorulin.aicodehelper.store;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的会话记忆存储（仅作缓存）
 * 生产环境建议使用 PostgreSQL 持久化 + Redis 缓存的混合方案
 */
@Slf4j
@Component
public class RedisChatMemoryStore {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisChatMemoryStore(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private static final String KEY_PREFIX = "chat:memory:";
    private static final long TTL_HOURS = 2; // 缩短为 2 小时，只缓存活跃会话

    /**
     * 获取消息列表
     */
    @SuppressWarnings("unchecked")
    public List<Object> getMessages(Object memoryId) {
        String key = KEY_PREFIX + memoryId;
        log.debug("从 Redis 获取会话记忆：{}", key);
        return (List<Object>) redisTemplate.opsForValue().get(key);
    }

    /**
     * 更新消息列表
     */
    public void updateMessages(Object memoryId, Object messages) {
        String key = KEY_PREFIX + memoryId;
        log.debug("更新会话记忆到 Redis：{}", key);
        // 设置过期时间，自动清理不活跃的会话
        redisTemplate.opsForValue().set(key, messages, TTL_HOURS, TimeUnit.HOURS);
    }

    /**
     * 删除消息
     */
    public void deleteMessages(Object memoryId) {
        String key = KEY_PREFIX + memoryId;
        log.debug("删除会话记忆：{}", key);
        redisTemplate.delete(key);
    }
}
