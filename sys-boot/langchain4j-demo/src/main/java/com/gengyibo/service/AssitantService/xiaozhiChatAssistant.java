package com.gengyibo.service.AssitantService;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(chatMemoryProvider = "chatMemoryProvider",
           tools = "appointmentTools" ,
         contentRetriever = "contentRetrieverXiazhi"
        )
public interface xiaozhiChatAssistant {

    @SystemMessage(fromResource = "static/test01.txt")
    String chat(@MemoryId Long memoryId,@UserMessage String message );
}
