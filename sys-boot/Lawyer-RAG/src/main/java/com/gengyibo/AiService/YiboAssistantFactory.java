package com.gengyibo.AiService;

import com.gengyibo.config.ragConfig.ContentRetrieverFactory;
import com.gengyibo.service.LawyerSystemPromptService;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class YiboAssistantFactory {

    @Autowired
    private ChatMemoryProvider chatMemoryProvider;
    @Autowired
    private ContentRetrieverFactory retrieverFactory;
    @Autowired
    private StreamingChatModel streamingChatModel; // 注入通义千问流式模型

    @Autowired
    private LawyerSystemPromptService lawyerSystemPromptService;

    // 为指定律师创建专属AI助手
    public YiboAssistant createAssistant(String lawyerId) {
        // 1. 获取当前律师最终使用的提示词
        String systemPrompt = lawyerSystemPromptService.getEffectivePrompt(lawyerId);
        //获取专属检索器
        ContentRetriever retriever = retrieverFactory.createRetriever(lawyerId);

        return AiServices.builder(YiboAssistant.class)
                .chatMemoryProvider(chatMemoryProvider)
                .contentRetriever(retriever)
                .streamingChatModel(streamingChatModel)
                .build();
    }
}
