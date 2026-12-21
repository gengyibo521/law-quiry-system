package com.gengyibo.lawsystem.config.ragConfig;

import com.gengyibo.lawsystem.entity.AIEntity.ChatMemory;
import com.gengyibo.lawsystem.mapper.ChatMemoryMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class MySqlChatMemoryStore implements ChatMemoryStore {

    @Autowired
    private ChatMemoryMapper chatMemoryMapper;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        if (!StringUtils.hasText(memoryId.toString()) || chatMemoryMapper == null) {
            return new ArrayList<>();
        }

        try {
            ChatMemory chatMemory = chatMemoryMapper.selectByMemoryId(memoryId.toString());
            if (chatMemory != null && StringUtils.hasText(chatMemory.getMessages())) {
                return fromJson(chatMemory.getMessages());
            }
        } catch (Exception e) {
            log.error("获取聊天记忆失败 memoryId:{}", memoryId, e);
        }
        return new ArrayList<>();
    }
    // 消息转JSON
    public static String toJson(List<ChatMessage> messages) {
        return ChatMessageSerializer.messagesToJson(messages);
    }

    // JSON转消息
    public static List<ChatMessage> fromJson(String json) {
        return ChatMessageDeserializer.messagesFromJson(json);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        String memoryIdStr = memoryId.toString();
        if (!StringUtils.hasText(memoryIdStr) || chatMemoryMapper == null || list == null) {
            return;
        }

        try {
            String messagesJson = toJson(list);

            ChatMemory chatMemory = new ChatMemory();
            chatMemory.setMemoryId(memoryIdStr);
            chatMemory.setMessages(messagesJson);

            // 先更新，不存在则插入
            int rows = chatMemoryMapper.updateByMemoryId(chatMemory);
            if (rows == 0) {
                chatMemoryMapper.insert(chatMemory);
            }
        } catch (Exception e) {
            log.error("更新聊天记忆失败 memoryId:{}", memoryId, e);
        }

    }

    @Override
    public void deleteMessages(Object memoryId) {
        String memoryIdStr = memoryId.toString();

        if (!StringUtils.hasText(memoryIdStr) || chatMemoryMapper == null) {
            return;
        }
        try {
            chatMemoryMapper.deleteByMemoryId(memoryIdStr);
        } catch (Exception e) {
            log.error("删除聊天记忆失败 memoryId:{}", memoryIdStr, e);
        }
    }
}
