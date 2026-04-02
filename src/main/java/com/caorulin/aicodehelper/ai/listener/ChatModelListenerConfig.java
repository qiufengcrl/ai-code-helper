package com.caorulin.aicodehelper.ai.listener;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 聊天模型监听器配置
 * 用于记录和日志 AI 模型的请求、响应和错误信息
 */
@Configuration
@Slf4j
public class ChatModelListenerConfig {

    /**
     * 创建聊天模型监听器
     * 
     * @return ChatModelListener 监听器实例
     */
    @Bean
    ChatModelListener chatModelListener() {
        return new ChatModelListener() {
            /**
             * 请求回调 - 在发送请求给 AI 模型前触发
             * 记录用户消息和请求参数
             */
            @Override
            public void onRequest(ChatModelRequestContext requestContext) {
                log.info("📤 [AI 请求] 正在调用 AI 模型...");
            }

            /**
             * 响应回调 - 在收到 AI 模型响应后触发
             * 记录 AI 回复内容和元数据
             */
            @Override
            public void onResponse(ChatModelResponseContext responseContext) {
                log.info("📥 [AI 响应] AI 已回复");
            }

            /**
             * 错误回调 - 在 AI 模型调用失败时触发
             * 记录错误信息和异常堆栈
             */
            @Override
            public void onError(ChatModelErrorContext errorContext) {
                log.error("❌ [AI 错误] {}", errorContext.error().getMessage(), errorContext.error());
            }
        };
    }
}
