package com.caorulin.aicodehelper.repository;

import com.caorulin.aicodehelper.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户会话数据访问层
 */
@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    /**
     * 根据用户 ID 查询所有会话（按更新时间倒序）
     */
    List<ChatSession> findByUserIdOrderByUpdatedAtDesc(Long userId);

    /**
     * 根据用户 ID 删除所有会话
     */
    void deleteByUserId(Long userId);
}
