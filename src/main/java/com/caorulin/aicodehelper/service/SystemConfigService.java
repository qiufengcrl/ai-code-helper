package com.caorulin.aicodehelper.service;

import com.caorulin.aicodehelper.entity.SystemConfig;
import com.caorulin.aicodehelper.repository.SystemConfigRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 系统配置服务
 */
@Slf4j
@Service
public class SystemConfigService {

    @Resource
    private SystemConfigRepository systemConfigRepository;

    /**
     * 获取配置值
     */
    public String getConfigValue(String configKey, String defaultValue) {
        return systemConfigRepository.findByConfigKey(configKey)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }

    /**
     * 获取布尔配置
     */
    public boolean getBooleanConfig(String configKey, boolean defaultValue) {
        return systemConfigRepository.findByConfigKey(configKey)
                .map(SystemConfig::getEnabled)
                .orElse(defaultValue);
    }

    /**
     * 更新配置
     */
    public void updateConfig(String configKey, String configValue, String description, boolean enabled) {
        systemConfigRepository.findByConfigKey(configKey)
                .ifPresentOrElse(config -> {
                    config.setConfigValue(configValue);
                    config.setDescription(description);
                    config.setEnabled(enabled);
                    config.setUpdatedAt(LocalDateTime.now());
                    systemConfigRepository.save(config);
                }, () -> {
                    SystemConfig newConfig = new SystemConfig();
                    newConfig.setConfigKey(configKey);
                    newConfig.setConfigValue(configValue);
                    newConfig.setDescription(description);
                    newConfig.setEnabled(enabled);
                    newConfig.setCreatedAt(LocalDateTime.now());
                    newConfig.setUpdatedAt(LocalDateTime.now());
                    systemConfigRepository.save(newConfig);
                });
    }

    /**
     * 初始化默认配置
     */
    public void initDefaultConfigs() {
        // 会话记忆配置
        saveIfNotExists("memory.enabled", "false", "是否启用会话记忆");
        saveIfNotExists("memory.max-messages", "10", "每个会话最大消息数");

        // RAG 配置
        saveIfNotExists("rag.enabled", "false", "是否启用 RAG");
        saveIfNotExists("rag.max-segment-size", "1000", "文档分割最大字符数");
        saveIfNotExists("rag.segment-overlap", "200", "文档分割重叠字符数");
        saveIfNotExists("rag.max-results", "5", "检索结果最大数量");
        saveIfNotExists("rag.min-score", "0.75", "检索结果最小相似度分数");

        // MCP 配置
        saveIfNotExists("mcp.enabled", "false", "是否启用 MCP");
    }

    private void saveIfNotExists(String key, String value, String description) {
        if (!systemConfigRepository.findByConfigKey(key).isPresent()) {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setDescription(description);
            config.setEnabled(Boolean.parseBoolean(value));
            config.setCreatedAt(LocalDateTime.now());
            config.setUpdatedAt(LocalDateTime.now());
            systemConfigRepository.save(config);
        }
    }
}
