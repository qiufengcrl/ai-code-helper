package com.caorulin.aicodehelper.config;

import com.caorulin.aicodehelper.service.SystemConfigService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置
 */
@Configuration
public class RedisConfig {

    @Resource
    private SystemConfigService systemConfigService;

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        // 从数据库获取配置
        String host = systemConfigService.getConfigValue("redis.host", "172.16.62.254");
        int port = Integer.parseInt(systemConfigService.getConfigValue("redis.port", "6379"));
        String password = systemConfigService.getConfigValue("redis.password", "");
        int database = Integer.parseInt(systemConfigService.getConfigValue("redis.database", "0"));
        
        LettuceConnectionFactory factory = new LettuceConnectionFactory(host, port);
        
        if (password != null && !password.isEmpty()) {
            factory.setPassword(password);
        }
        factory.setDatabase(database);
        return factory;
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory());

        // Key 序列化
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Value 序列化
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        template.afterPropertiesSet();
        return template;
    }
}
