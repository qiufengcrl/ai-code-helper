package com.caorulin.aicodehelper.ai;

import com.caorulin.aicodehelper.ai.tools.InterviewQuestionTool;
import com.caorulin.aicodehelper.service.SystemConfigService;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class AiCodeHelperServiceFactory {

    @Autowired(required = false)
    private ChatModel myQwenChatModel;

    @Autowired(required = false)
    private ContentRetriever contentRetriever;

    @Autowired(required = false)
    private McpToolProvider mcpToolProvider;

    @Autowired(required = false)
    private StreamingChatModel qwenStreamingChatModel;

    @Resource
    private SystemConfigService systemConfigService;

    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        // 检查模型是否可用
        if (myQwenChatModel == null || qwenStreamingChatModel == null) {
            log.error("AI 模型未配置，请在前端配置 API Key 后重启应用");
            throw new IllegalStateException("AI 模型未配置，请先配置 API Key");
        }

        // 从数据库获取配置
        int maxMessages = Integer.parseInt(systemConfigService.getConfigValue("memory.max-messages", "10"));

        // 构造基础构建器（包含记忆和基础工具）
        var baseBuilder = AiServices.builder(AiCodeHelperService.class)
                .chatModel(myQwenChatModel)
                .streamingChatModel(qwenStreamingChatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(maxMessages))
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(maxMessages))
                .tools(new InterviewQuestionTool());

        return new AiCodeHelperService() {
            @Override
            public reactor.core.publisher.Flux<String> chatStream(int memoryId, String userMessage,
                                                                   Boolean ragEnabled, Boolean mcpEnabled) {
                // 根据开关参数动态控制 RAG 和 MCP
                boolean useRag = ragEnabled != null && ragEnabled;
                boolean useMcp = mcpEnabled != null && mcpEnabled;

                log.info("🤖 AI 请求 - memoryId: {}, RAG: {}, MCP: {}", memoryId, useRag, useMcp);
                log.debug("组件状态 - contentRetriever: {}, mcpToolProvider: {}", 
                         contentRetriever != null ? "已配置" : "未配置",
                         mcpToolProvider != null ? "已配置" : "未配置");

                // 每次调用时根据开关参数构建临时的 AI Service
                var tempBuilder = baseBuilder;

                // 动态添加 RAG
                if (useRag) {
                    if (contentRetriever != null) {
                        tempBuilder = tempBuilder.contentRetriever(contentRetriever);
                        log.info("✅ 启用 RAG 功能");
                    } else {
                        log.warn("⚠️ 尝试启用 RAG，但 contentRetriever 未配置");
                    }
                }

                // 动态添加 MCP
                if (useMcp) {
                    if (mcpToolProvider != null) {
                        tempBuilder = tempBuilder.toolProvider(mcpToolProvider);
                        log.info("✅ 启用 MCP 功能");
                    } else {
                        log.warn("⚠️ 尝试启用 MCP，但 mcpToolProvider 未配置");
                    }
                }

                return tempBuilder.build().chatStream(memoryId, userMessage, ragEnabled, mcpEnabled);
            }
        };
    }
}
