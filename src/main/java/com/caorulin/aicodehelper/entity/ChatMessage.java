package com.caorulin.aicodehelper.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chat_message")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 会话 ID
     */
    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    /**
     * 消息索引（用于排序）
     */
    @Column(name = "message_index", nullable = false)
    private Integer messageIndex;

    /**
     * 角色：USER, AI, SYSTEM
     */
    @Column(name = "role", nullable = false, length = 50)
    private String role;

    /**
     * 消息内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 消耗的 token 数
     */
    @Column(name = "tokens_used")
    private Integer tokensUsed;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
