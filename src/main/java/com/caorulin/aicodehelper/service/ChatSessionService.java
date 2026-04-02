package com.caorulin.aicodehelper.service;

import com.caorulin.aicodehelper.entity.ChatSession;
import com.caorulin.aicodehelper.repository.ChatSessionRepository;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 用户会话服务
 */
@Slf4j
@Service
public class ChatSessionService {

    @Resource
    private ChatSessionRepository chatSessionRepository;

    /**
     * 获取用户的所有会话
     */
    public List<ChatSession> getUserSessions(Long userId) {
        log.info("📚 获取用户会话列表 - userId: {}", userId);
        return chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    /**
     * 创建新会话
     */
    @Transactional
    public ChatSession createSession(Long userId, String title) {
        log.info("🆕 创建新会话 - userId: {}, title: {}", userId, title);
        
        ChatSession session = ChatSession.builder()
                .userId(userId)
                .title(title)
                .enabled(true)
                .build();
        
        return chatSessionRepository.save(session);
    }

    /**
     * 更新会话标题
     */
    @Transactional
    public void updateSessionTitle(Long sessionId, String title) {
        log.info("✏️ 更新会话标题 - sessionId: {}, title: {}", sessionId, title);
        
        chatSessionRepository.findById(sessionId)
                .ifPresent(session -> {
                    session.setTitle(title);
                    chatSessionRepository.save(session);
                });
    }

    /**
     * 删除会话
     */
    @Transactional
    public void deleteSession(Long sessionId) {
        log.info("🗑️ 删除会话 - sessionId: {}", sessionId);
        chatSessionRepository.deleteById(sessionId);
    }

    /**
     * 批量删除会话
     */
    @Transactional
    public void deleteBatchSessions(List<Long> sessionIds) {
        log.info("🗑️ 批量删除会话 - count: {}", sessionIds.size());
        chatSessionRepository.deleteAllById(sessionIds);
    }

    /**
     * 根据 ID 获取会话
     */
    public Optional<ChatSession> getSessionById(Long sessionId) {
        return chatSessionRepository.findById(sessionId);
    }
}
