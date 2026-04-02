package com.caorulin.aicodehelper.controller;

import com.caorulin.aicodehelper.ai.AiCodeHelperService;
import com.caorulin.aicodehelper.entity.ChatMessage;
import com.caorulin.aicodehelper.service.ChatMemoryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@RestController
@RequestMapping("/ai")
public class AiController {
    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Resource
    private ChatMemoryService chatMemoryService;

    @GetMapping("/chat")
    public Flux<ServerSentEvent<String>> chat(
            int memoryId,
            String userMessage,
            boolean ragEnabled,
            boolean mcpEnabled) {

        // 保存用户消息到数据库
        chatMemoryService.saveUserMessage((long) memoryId, userMessage);
        log.info("📥 收到用户消息 - memoryId: {}, message: {}", memoryId, userMessage);

        // 用于统计 token 数
        AtomicInteger tokenCount = new AtomicInteger(0);
        StringBuilder fullResponse = new StringBuilder();

        return aiCodeHelperService.chatStream(memoryId, userMessage, ragEnabled, mcpEnabled)
                .doOnNext(chunk -> {
                    fullResponse.append(chunk);
                    // 简单估算 token 数（中文字符数）
                    tokenCount.addAndGet(chunk.length());
                })
                .doOnComplete(() -> {
                    // 流式响应完成后，保存 AI 回复到数据库
                    chatMemoryService.saveAiMessage((long) memoryId, fullResponse.toString(), tokenCount.get());
                    log.info("✅ 对话完成 - memoryId: {}, tokens: {}", memoryId, tokenCount.get());
                })
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }
}
