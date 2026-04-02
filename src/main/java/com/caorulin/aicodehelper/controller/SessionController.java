package com.caorulin.aicodehelper.controller;

import com.caorulin.aicodehelper.entity.ChatMessage;
import com.caorulin.aicodehelper.entity.ChatSession;
import com.caorulin.aicodehelper.service.ChatMemoryService;
import com.caorulin.aicodehelper.service.ChatSessionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会话管理 Controller
 * 用于管理聊天会话（单据）
 */
@Slf4j
@RestController
@RequestMapping("/session")
public class SessionController {

    @Resource
    private ChatMemoryService chatMemoryService;

    @Resource
    private ChatSessionService chatSessionService;

    /**
     * 获取用户的所有会话
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getUserSessions(@RequestParam Long userId) {
        log.info("📚 获取用户会话列表 - userId: {}", userId);
        
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatSession> sessions = chatSessionService.getUserSessions(userId);
            result.put("success", true);
            result.put("data", sessions);
            result.put("count", sessions.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取用户会话失败：{}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "获取会话列表失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 创建新会话
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createSession(@RequestBody Map<String, Object> params) {
        log.info("🆕 收到创建会话请求 - params: {}", params);
        
        try {
            Object userIdObj = params.get("userId");
            String title = (String) params.get("title");
            
            if (userIdObj == null) {
                throw new IllegalArgumentException("userId 不能为空");
            }
            
            Long userId = Long.valueOf(userIdObj.toString());
            
            log.info("🆕 创建新会话 - userId: {}, title: {}", userId, title);
            
            ChatSession session = chatSessionService.createSession(userId, title);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", session);
            result.put("message", "创建成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("❌ 创建会话失败：{}", e.getMessage(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "创建失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 获取会话的所有消息
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionMessages(@PathVariable Long sessionId) {
        log.info("📚 获取会话消息 - sessionId: {}", sessionId);
        
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatMessage> messages = chatMemoryService.getMessagesBySessionId(sessionId);
            result.put("success", true);
            result.put("data", messages);
            result.put("count", messages.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取会话消息失败：{}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "获取会话消息失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 删除会话的所有消息
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Map<String, Object>> deleteSession(@PathVariable Long sessionId) {
        log.info("🗑️ 删除会话 - sessionId: {}", sessionId);
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 删除会话的消息
            chatMemoryService.deleteSessionMessages(sessionId);
            // 删除会话本身
            chatSessionService.deleteSession(sessionId);
            
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("删除会话失败：{}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 批量删除多个会话
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Map<String, Object>> deleteBatchSessions(@RequestBody List<Long> sessionIds) {
        log.info("🗑️ 批量删除会话 - count: {}", sessionIds.size());
        
        Map<String, Object> result = new HashMap<>();
        try {
            int successCount = 0;
            int failCount = 0;
            
            for (Long sessionId : sessionIds) {
                try {
                    // 删除会话的消息
                    chatMemoryService.deleteSessionMessages(sessionId);
                    // 删除会话本身
                    chatSessionService.deleteSession(sessionId);
                    successCount++;
                } catch (Exception e) {
                    log.error("删除会话 {} 失败：{}", sessionId, e.getMessage());
                    failCount++;
                }
            }
            
            result.put("success", true);
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("message", String.format("批量删除完成，成功 %d 个，失败 %d 个", successCount, failCount));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("批量删除会话失败：{}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "批量删除失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
