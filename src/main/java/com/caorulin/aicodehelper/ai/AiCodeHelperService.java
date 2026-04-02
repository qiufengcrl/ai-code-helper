package com.caorulin.aicodehelper.ai;

import com.caorulin.aicodehelper.ai.guardrail.SafeInputGuarail;
import dev.langchain4j.service.*;
import dev.langchain4j.service.guardrail.InputGuardrails;
import reactor.core.publisher.Flux;


@InputGuardrails({SafeInputGuarail.class})
public interface AiCodeHelperService {

    // 流式输出（支持用户动态控制 RAG 和 MCP）
    Flux<String> chatStream(@MemoryId int memoryId, @UserMessage String userMessage,
                           @V("ragEnabled") Boolean ragEnabled, @V("mcpEnabled") Boolean mcpEnabled);
}
