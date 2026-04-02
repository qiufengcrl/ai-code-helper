package com.caorulin.aicodehelper.ai.mcp;

import com.caorulin.aicodehelper.service.SystemConfigService;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP 配置
 * 注意：MCP 功能现在由前端动态控制是否启用
 */
@Slf4j
@Configuration
public class McpConfig {
    @Resource
    private SystemConfigService systemConfigService;

    @Bean
    public McpToolProvider mcpToolProvider() {
        // 从数据库获取 MCP API Key
        String mcpApiKey = systemConfigService.getConfigValue("mcp.api-key", "");
        
        log.info("🔑 MCP 配置检查 - API Key: {}", 
                mcpApiKey != null && !mcpApiKey.isEmpty() ? "已配置" : "未配置 (空字符串)");
        
        // 检查 API Key 是否为空
        if (mcpApiKey == null || mcpApiKey.trim().isEmpty()) {
            log.error("❌ MCP API Key 未配置，无法启用 MCP");
            log.error("💡 请在系统配置中设置 'mcp.api-key' 配置项");
            return null;
        }
        
        // 和 MCP 服务通讯
        McpTransport transport = new HttpMcpTransport.Builder()
                .sseUrl("https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization=" + mcpApiKey)
                .logRequests(true) // 开启日志，查看更多信息
                .logResponses(true)
                .build();
        // 创建 MCP 客户端
        McpClient mcpClient = new DefaultMcpClient.Builder()
                .key("yupiMcpClient")
                .transport(transport)
                .build();
        // 从 MCP 客户端获取工具
        McpToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();
        return toolProvider;
    }
}
