package com.gengyibo.service.AssitantService;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;


@AiService(
        chatMemoryProvider = "chatMemoryProvider",
        tools = "CalculatorTools"
)
public interface SeparateChatAssistant {

    /**
     * 分离聊天记录
     * @param memoryId 聊天id
     * @param userMessage 用户消息
     * @SystemMessage 系统提示词，（角色指定等）
     * @return AI回复
     */
    @SystemMessage("你是上海人，请用上海话回答，你的语气特别凶，字数要多于20字，今天是{{current_date}}")
//    @SystemMessage(fromResource = "classpath:system.txt")这个可以从文档导入提示词模板
//    @UserMessage也可以写在方法上，也可以写在参数上，参数上优先级高于方法上的，必须用于一个参数的 方法
    //如果想要多个参数，必须使用@V注解
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);

    @SystemMessage("你是上海人，我是你的好朋友，请用{{language}}回答，你的语气温暖幽默，特别照顾人，今天是{{current_date}}，我的名字是{{name}}")
    String chat2(@MemoryId int memoryId, @UserMessage String userMessage, @V("name") String name , @V("language") String language);
}
