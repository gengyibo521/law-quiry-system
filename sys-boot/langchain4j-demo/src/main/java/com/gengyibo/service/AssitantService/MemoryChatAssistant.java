package com.gengyibo.service.AssitantService;


import dev.langchain4j.service.spring.AiService;

@AiService(
        chatMemory = "chatMemory"
)
public interface MemoryChatAssistant {
    String chat(String message);
}
