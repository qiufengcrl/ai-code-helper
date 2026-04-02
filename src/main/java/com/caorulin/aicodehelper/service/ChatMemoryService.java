package com.caorulin.aicodehelper.service;

import com.caorulin.aicodehelper.entity.ChatMessage;
import com.caorulin.aicodehelper.repository.ChatMessageRepository;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天记忆服务
 * 用于保存和查询聊天记录到数据库
 */
@Slf4j
@Service
public class ChatMemoryService {

    @Resource
    private ChatMessageRepository chatMessageRepository;

    /**
     * 保存用户消息
     */
    @Transactional
    public void saveUserMessage(Long sessionId, String message) {
        Integer maxIndex = chatMessageRepository.findMaxMessageIndexBySessionId(sessionId);
        int nextIndex = (maxIndex == null) ? 0 : maxIndex + 1;

        ChatMessage chatMessage = ChatMessage.builder()
                .sessionId(sessionId)
                .messageIndex(nextIndex)
                .role("USER")
                .content(message)
                .build();

        chatMessageRepository.save(chatMessage);
        log.info("💬 保存用户消息 - sessionId: {}, message: {}", sessionId, message.substring(0, Math.min(50, message.length())));
    }

    /**
     * 保存 AI 消息
     */
    @Transactional
    public void saveAiMessage(Long sessionId, String message, Integer tokensUsed) {
        Integer maxIndex = chatMessageRepository.findMaxMessageIndexBySessionId(sessionId);
        int nextIndex = (maxIndex == null) ? 0 : maxIndex + 1;

        ChatMessage chatMessage = ChatMessage.builder()
                .sessionId(sessionId)
                .messageIndex(nextIndex)
                .role("AI")
                .content(message)
                .tokensUsed(tokensUsed)
                .build();

        chatMessageRepository.save(chatMessage);
        log.info("🤖 保存 AI 消息 - sessionId: {}, tokens: {}", sessionId, tokensUsed);
    }

    /**
     * 获取会话的所有消息
     */
    public List<ChatMessage> getMessagesBySessionId(Long sessionId) {
        log.info("📚 获取会话消息 - sessionId: {}", sessionId);
        return chatMessageRepository.findBySessionIdOrderByMessageIndexAsc(sessionId);
    }

    /**
     * 删除会话的所有消息
     */
    public void deleteSessionMessages(Long sessionId) {
        log.info("🗑️ 删除会话消息 - sessionId: {}", sessionId);
        chatMessageRepository.deleteBySessionId(sessionId);
    }
}
