package com.gengyibo.controller.user;

import com.gengyibo.AiService.YiboAssistantFactory;
import com.gengyibo.entity.ChatForm;
import com.gengyibo.service.LawyerSystemPromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AISegment")
public class AiController {
    @Autowired
    private YiboAssistantFactory assistantFactory;
    @Autowired
    private LawyerSystemPromptService lawyerSystemPromptService;

    @Operation(summary = "与AI律师对话（律师隔离版）")
    @PostMapping(value = "/chatSegment", produces = "text/text_stream;charset=utf-8")
    public Flux<String> chatSegment(@RequestBody ChatForm chatForm) {
        // 1. 校验租户标识（必传）
        if (chatForm.getLawyerId() == null || chatForm.getLawyerId().isEmpty()) {
            return Flux.just("❌ 请指定律师ID后再对话哦～");
        }
        // 2. 创建专属AI助手并对话
        try {
            var assistant = assistantFactory.createAssistant(chatForm.getLawyerId());
            String systemPrompt = lawyerSystemPromptService.getEffectivePrompt(chatForm.getLawyerId());
            return assistant.chat(chatForm.getMemoryId(), chatForm.getMessage(), systemPrompt);
        } catch (Exception e) {
            return Flux.just("❌ 对话出错啦：" + e.getMessage() + "😥");
        }
    }
}
