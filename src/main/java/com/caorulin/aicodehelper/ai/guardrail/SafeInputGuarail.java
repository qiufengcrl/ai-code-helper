package com.caorulin.aicodehelper.ai.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import java.util.Set;

/**
 * 安全检测输入护轨
 */
public class SafeInputGuarail implements InputGuardrail {

    private static final Set<String> sensitiveWords = Set.of("kill", "evil", "枪械");

    /**
     * 检测用户输入是否安全
     */
    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String inputText = userMessage.singleText();

        // 检查英文敏感词（按单词分割）
        String lowerInput = inputText.toLowerCase();
        String[] words = lowerInput.split("\\W+");
        for (String word : words) {
            if (!word.isEmpty() && sensitiveWords.contains(word)) {
                return fatal("检测到敏感词: " + word);
            }
        }

        // 检查中文敏感词（直接匹配子串）
        for (String sensitiveWord : sensitiveWords) {
            if (inputText.contains(sensitiveWord)) {
                return fatal("检测到敏感词: " + sensitiveWord);
            }
        }

        return success();
    }
}
