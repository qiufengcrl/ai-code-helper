package com.caorulin.aicodehelper.ai.factory;

import com.caorulin.aicodehelper.service.ModelConfigService;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * AI 模型工厂
 * 根据数据库配置动态创建不同厂商的模型实例
 * 支持应用启动后首次加载和手动刷新
 */
@Slf4j
@Component
public class AiModelFactory implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private ModelConfigService modelConfigService;

    @Resource
    private ChatModelListener chatModelListener;

    @Resource
    private ApplicationContext applicationContext;

    // 标记是否已初始化
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * 应用启动完成后自动初始化模型
     */
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (initialized.compareAndSet(false, true)) {
            log.info("应用就绪，初始化模型...");
            initializeModels();
        }
    }

    /**
     * 初始化所有模型 Bean（延迟加载）
     */
    private void initializeModels() {
        String provider = modelConfigService.getModelProvider();
        log.info("当前模型提供商：{}", provider);
        
        // Spring 会自动创建 @Bean 标记的 Bean，无需手动调用
        log.info("模型 Bean 已注册到 Spring 容器，按需创建");
    }

    /**
     * 刷新模型配置（手动调用）
     * 从数据库重新读取配置并重建 Bean
     */
    public void refreshModels() {
        log.info("刷新模型配置...");
        initialized.set(false);
        onApplicationEvent(null);
    }

    /**
     * 创建聊天模型（非流式）
     * 使用 @Qualifier 避免 Bean 名称冲突
     */
    @Bean("chatModel")
    public ChatModel chatModel() {
        String provider = modelConfigService.getModelProvider();
        log.info("创建聊天模型，提供商：{}", provider);

        switch (provider.toLowerCase()) {
            case "qwen":
                return createQwenChatModel();
            case "deepseek":
                return createDeepSeekChatModel();
            case "glm":
                return createGlmChatModel();
            default:
                log.warn("未知模型提供商：{}，使用通义千问", provider);
                return createQwenChatModel();
        }
    }

    /**
     * 创建流式聊天模型
     */
    @Bean("streamingChatModel")
    public StreamingChatModel streamingChatModel() {
        String provider = modelConfigService.getModelProvider();
        log.info("创建流式聊天模型，提供商：{}", provider);

        switch (provider.toLowerCase()) {
            case "qwen":
                return createQwenStreamingChatModel();
            case "deepseek":
                return createDeepSeekStreamingChatModel();
            case "glm":
                return createGlmStreamingChatModel();
            default:
                log.warn("未知模型提供商：{}，使用通义千问", provider);
                return createQwenStreamingChatModel();
        }
    }

    /**
     * 创建嵌入模型
     */
    @Bean("embeddingModel")
    public EmbeddingModel embeddingModel() {
        String provider = modelConfigService.getModelProvider();
        log.info("创建嵌入模型，提供商：{}", provider);

        switch (provider.toLowerCase()) {
            case "qwen":
                return createQwenEmbeddingModel();
            default:
                log.warn("未知模型提供商：{}，使用通义千问", provider);
                return createQwenEmbeddingModel();
        }
    }

    // ========== 通义千问模型创建方法 ==========

    private ChatModel createQwenChatModel() {
        String apiKey = modelConfigService.getApiKey("qwen");
        String modelName = modelConfigService.getChatModelName("qwen");
        
        // 检查 API Key 是否为空
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("通义千问 API Key 未配置，跳过聊天模型创建");
            return null;
        }
        
        log.info("初始化通义千问聊天模型：{}", modelName);

        return QwenChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .listeners(List.of(chatModelListener))
                .build();
    }

    private StreamingChatModel createQwenStreamingChatModel() {
        String apiKey = modelConfigService.getApiKey("qwen");
        String modelName = modelConfigService.getStreamingChatModelName("qwen");
        
        // 检查 API Key 是否为空
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("通义千问 API Key 未配置，跳过流式聊天模型创建");
            return null;
        }
        
        log.info("初始化通义千问流式聊天模型：{}", modelName);

        return QwenStreamingChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .listeners(List.of(chatModelListener))
                .build();
    }

    private EmbeddingModel createQwenEmbeddingModel() {
        String apiKey = modelConfigService.getApiKey("qwen");
        String modelName = modelConfigService.getEmbeddingModelName("qwen");
        
        // 检查 API Key 是否为空
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("通义千问 API Key 未配置，跳过嵌入模型创建");
            return null;
        }
        
        log.info("初始化通义千问嵌入模型：{}", modelName);

        return QwenEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }

    // ========== DeepSeek 模型创建方法（预留）==========

    private ChatModel createDeepSeekChatModel() {
        String apiKey = modelConfigService.getApiKey("deepseek");
        String modelName = modelConfigService.getChatModelName("deepseek");
        log.info("初始化 DeepSeek 聊天模型：{}", modelName);

        // TODO: 待实现 DeepSeek 模型
        throw new UnsupportedOperationException("DeepSeek 模型暂未实现");
    }

    private StreamingChatModel createDeepSeekStreamingChatModel() {
        String apiKey = modelConfigService.getApiKey("deepseek");
        String modelName = modelConfigService.getStreamingChatModelName("deepseek");
        log.info("初始化 DeepSeek 流式聊天模型：{}", modelName);

        // TODO: 待实现 DeepSeek 流式模型
        throw new UnsupportedOperationException("DeepSeek 流式模型暂未实现");
    }

    // ========== GLM 模型创建方法（预留）==========

    private ChatModel createGlmChatModel() {
        String apiKey = modelConfigService.getApiKey("glm");
        String modelName = modelConfigService.getChatModelName("glm");
        log.info("初始化 GLM 聊天模型：{}", modelName);

        // TODO: 待实现 GLM 模型
        throw new UnsupportedOperationException("GLM 模型暂未实现");
    }

    private StreamingChatModel createGlmStreamingChatModel() {
        String apiKey = modelConfigService.getApiKey("glm");
        String modelName = modelConfigService.getStreamingChatModelName("glm");
        log.info("初始化 GLM 流式聊天模型：{}", modelName);

        // TODO: 待实现 GLM 流式模型
        throw new UnsupportedOperationException("GLM 流式模型暂未实现");
    }
}
