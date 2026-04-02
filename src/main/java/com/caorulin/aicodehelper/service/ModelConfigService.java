package com.caorulin.aicodehelper.service;

import com.caorulin.aicodehelper.entity.SystemConfig;
import com.caorulin.aicodehelper.repository.SystemConfigRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * AI 模型配置服务
 * 从数据库动态加载和管理模型配置
 */
@Slf4j
@Service
public class ModelConfigService {

    @Resource
    private SystemConfigRepository systemConfigRepository;

    /**
     * 获取当前使用的模型提供商
     */
    public String getModelProvider() {
        return getConfigValue("model.provider", "qwen");
    }

    /**
     * 获取指定模型的 API Key
     * 
     * @param provider 模型提供商（qwen、deepseek、glm）
     */
    public String getApiKey(String provider) {
        return getConfigValue("model." + provider + ".api-key", "");
    }

    /**
     * 获取聊天模型名称
     * 
     * @param provider 模型提供商
     */
    public String getChatModelName(String provider) {
        if ("qwen".equals(provider)) {
            return getConfigValue("model.qwen.chat-model", "qwen-max");
        } else if ("deepseek".equals(provider)) {
            return getConfigValue("model.deepseek.chat-model", "deepseek-chat");
        } else if ("glm".equals(provider)) {
            return getConfigValue("model.glm.chat-model", "glm-4");
        }
        return "";
    }

    /**
     * 获取流式聊天模型名称
     * 
     * @param provider 模型提供商
     */
    public String getStreamingChatModelName(String provider) {
        if ("qwen".equals(provider)) {
            return getConfigValue("model.qwen.streaming-chat-model", "qwen-max");
        }
        // 其他模型暂时使用相同的配置
        return getChatModelName(provider);
    }

    /**
     * 获取嵌入模型名称
     * 
     * @param provider 模型提供商
     */
    public String getEmbeddingModelName(String provider) {
        if ("qwen".equals(provider)) {
            return getConfigValue("model.qwen.embedding-model", "text-embedding-v2");
        }
        return "";
    }

    /**
     * 切换模型提供商
     * 
     * @param provider 新的模型提供商
     */
    public void switchModelProvider(String provider) {
        log.info("切换模型提供商为：{}", provider);
        updateConfig("model.provider", provider, "模型提供商：" + provider, true);
    }

    /**
     * 更新模型配置
     */
    public void updateModelConfig(String provider, String apiKey, String chatModel, String embeddingModel) {
        updateConfig("model." + provider + ".api-key", apiKey, provider + " API Key", !apiKey.isEmpty());
        updateConfig("model." + provider + ".chat-model", chatModel, provider + " 聊天模型", true);
        updateConfig("model." + provider + ".embedding-model", embeddingModel, provider + " 嵌入模型", true);
    }

    /**
     * 获取所有模型配置信息
     */
    public Map<String, Object> getAllModelConfigs() {
        Map<String, Object> configs = new HashMap<>();
        
        // 当前使用的提供商
        configs.put("currentProvider", getModelProvider());
        
        // 各模型提供商的配置
        Map<String, Map<String, String>> providers = new HashMap<>();
        
        // 通义千问
        Map<String, String> qwenConfig = new HashMap<>();
        qwenConfig.put("apiKey", maskApiKey(getApiKey("qwen")));
        qwenConfig.put("chatModel", getChatModelName("qwen"));
        qwenConfig.put("streamingChatModel", getStreamingChatModelName("qwen"));
        qwenConfig.put("embeddingModel", getEmbeddingModelName("qwen"));
        providers.put("qwen", qwenConfig);
        
        // DeepSeek
        Map<String, String> deepseekConfig = new HashMap<>();
        deepseekConfig.put("apiKey", maskApiKey(getApiKey("deepseek")));
        deepseekConfig.put("chatModel", getChatModelName("deepseek"));
        providers.put("deepseek", deepseekConfig);
        
        // GLM
        Map<String, String> glmConfig = new HashMap<>();
        glmConfig.put("apiKey", maskApiKey(getApiKey("glm")));
        glmConfig.put("chatModel", getChatModelName("glm"));
        providers.put("glm", glmConfig);
        
        configs.put("providers", providers);
        return configs;
    }

    /**
     * 脱敏显示 API Key
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "";
        }
        if (apiKey.length() > 8) {
            return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
        }
        return "****";
    }

    // ========== 辅助方法 ==========

    private String getConfigValue(String key, String defaultValue) {
        Optional<SystemConfig> config = systemConfigRepository.findByConfigKey(key);
        return config.map(SystemConfig::getConfigValue).orElse(defaultValue);
    }

    private void updateConfig(String key, String value, String description, boolean enabled) {
        systemConfigRepository.findByConfigKey(key)
                .ifPresentOrElse(config -> {
                    config.setConfigValue(value);
                    config.setDescription(description);
                    config.setEnabled(enabled);
                    systemConfigRepository.save(config);
                }, () -> {
                    SystemConfig newConfig = new SystemConfig();
                    newConfig.setConfigKey(key);
                    newConfig.setConfigValue(value);
                    newConfig.setDescription(description);
                    newConfig.setEnabled(enabled);
                    systemConfigRepository.save(newConfig);
                });
    }
}
