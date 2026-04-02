package com.caorulin.aicodehelper.repository;

import com.caorulin.aicodehelper.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 聊天消息数据访问层
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    /**
     * 根据会话 ID 查询所有消息（按索引排序）
     */
    List<ChatMessage> findBySessionIdOrderByMessageIndexAsc(Long sessionId);

    /**
     * 根据会话 ID 删除所有消息
     */
    void deleteBySessionId(Long sessionId);

    /**
     * 获取会话的最大消息索引
     */
    @Query("SELECT MAX(cm.messageIndex) FROM ChatMessage cm WHERE cm.sessionId = :sessionId")
    Integer findMaxMessageIndexBySessionId(@Param("sessionId") Long sessionId);
}
