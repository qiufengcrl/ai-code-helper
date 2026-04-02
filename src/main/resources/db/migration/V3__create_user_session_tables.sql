-- 用户会话表
CREATE TABLE IF NOT EXISTS user_session (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT UNIQUE NOT NULL,
    user_id BIGINT,
    title VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 会话消息表
CREATE TABLE IF NOT EXISTS chat_message (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT NOT NULL,
    message_index INT NOT NULL,
    role VARCHAR(50) NOT NULL,  -- USER, AI, SYSTEM
    content TEXT NOT NULL,
    tokens_used INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_session_message UNIQUE (session_id, message_index)
);

-- 创建索引
CREATE INDEX idx_user_session_id ON user_session(session_id);
CREATE INDEX idx_chat_message_session_id ON chat_message(session_id);
CREATE INDEX idx_chat_message_created_at ON chat_message(created_at);

-- 插入示例数据（可选）
-- INSERT INTO user_session (session_id, title) VALUES (123456, '第一次对话');
