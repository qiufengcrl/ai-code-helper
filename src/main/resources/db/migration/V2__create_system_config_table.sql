-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGSERIAL PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT,
    description VARCHAR(500),
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 初始化默认配置
INSERT INTO system_config (config_key, config_value, description, enabled) VALUES
-- 会话记忆配置
('memory.enabled', 'false', '是否启用会话记忆', false),
('memory.max-messages', '10', '每个会话最大消息数', true),

-- RAG 配置
('rag.enabled', 'false', '是否启用 RAG', false),
('rag.max-segment-size', '1000', '文档分割最大字符数', true),
('rag.segment-overlap', '200', '文档分割重叠字符数', true),
('rag.max-results', '5', '检索结果最大数量', true),
('rag.min-score', '0.75', '检索结果最小相似度分数', true),

-- MCP 配置
('mcp.enabled', 'false', '是否启用 MCP', false),

-- AI 模型配置
('model.provider', 'qwen', '模型提供商：qwen|deepseek|glm', true),
('model.qwen.api-key', 'sk-decd4aa063f042f7b60ff57f0d6f83fc', '通义千问 API Key', true),
('model.qwen.chat-model', 'qwen-max', '通义千问聊天模型名称', true),
('model.qwen.streaming-chat-model', 'qwen-max', '通义千问流式聊天模型名称', true),
('model.qwen.embedding-model', 'text-embedding-v2', '通义千问嵌入模型名称', true),
('model.deepseek.api-key', '', 'DeepSeek API Key', false),
('model.deepseek.chat-model', 'deepseek-chat', 'DeepSeek 聊天模型名称', false),
('model.glm.api-key', '', 'GLM API Key', false),
('model.glm.chat-model', 'glm-4', 'GLM 聊天模型名称', false)
ON CONFLICT (config_key) DO NOTHING;

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_system_config_updated_at
    BEFORE UPDATE ON system_config
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 创建索引
CREATE INDEX idx_system_config_key ON system_config(config_key);
CREATE INDEX idx_system_config_enabled ON system_config(enabled);
