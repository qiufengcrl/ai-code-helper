package com.caorulin.aicodehelper.controller;

import com.caorulin.aicodehelper.ai.factory.AiModelFactory;
import com.caorulin.aicodehelper.service.ModelConfigService;
import com.caorulin.aicodehelper.service.SystemConfigService;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统配置管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/config")
public class SystemConfigController {

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private ModelConfigService modelConfigService;

    @Resource
    private AiModelFactory aiModelFactory;

    /**
     * 获取所有配置
     */
    @GetMapping
    public Map<String, Object> getAllConfigs() {
        Map<String, Object> configs = new HashMap<>();
        
        // 会话记忆配置
        configs.put("memory", Map.of(
            "enabled", systemConfigService.getBooleanConfig("memory.enabled", false),
            "maxMessages", Integer.parseInt(systemConfigService.getConfigValue("memory.max-messages", "10"))
        ));
        
        // RAG 配置
        configs.put("rag", Map.of(
            "enabled", systemConfigService.getBooleanConfig("rag.enabled", false),
            "maxSegmentSize", Integer.parseInt(systemConfigService.getConfigValue("rag.max-segment-size", "1000")),
            "segmentOverlap", Integer.parseInt(systemConfigService.getConfigValue("rag.segment-overlap", "200")),
            "maxResults", Integer.parseInt(systemConfigService.getConfigValue("rag.max-results", "5")),
            "minScore", Double.parseDouble(systemConfigService.getConfigValue("rag.min-score", "0.75"))
        ));
        
        // MCP 配置
        configs.put("mcp", Map.of(
            "enabled", systemConfigService.getBooleanConfig("mcp.enabled", false)
        ));
        
        // AI 模型配置
        configs.put("model", modelConfigService.getAllModelConfigs());
        
        return configs;
    }

    /**
     * 更新配置
     */
    @PostMapping("/update")
    public Map<String, String> updateConfig(@RequestBody UpdateConfigRequest request) {
        log.info("更新配置：{} = {}", request.getKey(), request.getValue());
        
        systemConfigService.updateConfig(
            request.getKey(),
            request.getValue(),
            request.getDescription(),
            request.isEnabled()
        );
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "配置更新成功");
        return result;
    }

    /**
     * 切换模型提供商
     */
    @PostMapping("/model/switch")
    public Map<String, String> switchModel(@RequestBody SwitchModelRequest request) {
        log.info("切换模型提供商为：{}", request.getProvider());
        modelConfigService.switchModelProvider(request.getProvider());
        
        // 刷新模型配置（无需重启）
        try {
            aiModelFactory.refreshModels();
        } catch (Exception e) {
            log.error("刷新模型失败：{}", e.getMessage());
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "模型切换成功！");
        result.put("provider", request.getProvider());
        return result;
    }

    /**
     * 更新模型配置
     */
    @PostMapping("/model/update")
    public Map<String, String> updateModelConfig(@RequestBody UpdateModelConfigRequest request) {
        log.info("更新模型配置：{}", request.getProvider());
        modelConfigService.updateModelConfig(
            request.getProvider(),
            request.getApiKey(),
            request.getChatModel(),
            request.getEmbeddingModel()
        );
        
        // 如果是当前使用的提供商，立即刷新
        String currentProvider = modelConfigService.getModelProvider();
        if (currentProvider.equals(request.getProvider())) {
            try {
                aiModelFactory.refreshModels();
            } catch (Exception e) {
                log.error("刷新模型失败：{}", e.getMessage());
            }
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "配置更新成功！");
        return result;
    }

    @Data
    public static class UpdateConfigRequest {
        private String key;
        private String value;
        private String description;
        private boolean enabled;
    }

    @Data
    public static class SwitchModelRequest {
        private String provider;
    }

    @Data
    public static class UpdateModelConfigRequest {
        private String provider;
        private String apiKey;
        private String chatModel;
        private String embeddingModel;
    }
}
