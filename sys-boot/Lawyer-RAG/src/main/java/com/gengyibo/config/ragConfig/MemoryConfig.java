package com.gengyibo.config.ragConfig;


import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {


    // 创建一个ChatMemoryProvider，对话隔离+对话记忆
    @Bean
    ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(40)
                .build();
        //默认使用内存存储，也可以使用数据库存储，实现ChatMemoryStore接口，重写方法，然后.chatMemoryStore(mongoChatMemoryStore)
        //如果要添加持久化记忆，一定要实现ChatMemoryStore接口，重写方法，然后.chatMemoryStore(mongoChatMemoryStore)
    }
}
