package com.gengyibo.lawsystem.config.ragConfig;


import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MemoryConfig {

    @Autowired
    private ChatMemoryStore chatMemoryStore;


    // 创建一个ChatMemoryProvider，对话隔离+对话记忆
    @Bean
    ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(40)
                .chatMemoryStore(chatMemoryStore) // 使用数据库存储
                .build();
        //默认使用内存存储，也可以使用数据库存储，实现ChatMemoryStore接口，重写方法，然后.chatMemoryStore(mongoChatMemoryStore)
        //如果要添加持久化记忆，一定要实现ChatMemoryStore接口，重写方法，然后.chatMemoryStore(mongoChatMemoryStore)
    }



}
