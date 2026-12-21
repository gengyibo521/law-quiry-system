package com.gengyibo.AiService;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import reactor.core.publisher.Flux;

@AiService( chatMemoryProvider = "chatMemoryProvider",
        contentRetriever = "contentRetrieverYibo"
)
public interface YiboAssistant {

//    @SystemMessage(fromResource = "static/system.txt")
// 动态提示词需要通过参数传入，所以这里先定义一个占位方法
    @SystemMessage("{{systemPrompt}}")
    Flux<String> chat(@MemoryId Long memoryId, @UserMessage String userMessage, @V("systemPrompt") String systemPrompt);
}
