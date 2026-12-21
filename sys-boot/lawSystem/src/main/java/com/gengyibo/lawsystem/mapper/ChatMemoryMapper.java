package com.gengyibo.lawsystem.mapper;

import com.gengyibo.lawsystem.entity.AIEntity.ChatMemory;
import org.apache.ibatis.annotations.*;

/**
 * 聊天记忆Mapper
 */
@Mapper
public interface ChatMemoryMapper {

    @Select("SELECT * FROM chat_memory WHERE memory_id = #{memoryId}")
    ChatMemory selectByMemoryId(String memoryId);

    @Insert("INSERT INTO chat_memory (memory_id, messages, updated_at) VALUES (#{memoryId}, #{messages}, NOW())")
    int insert(ChatMemory chatMemory);

    @Update("UPDATE chat_memory SET messages = #{messages}, updated_at = NOW() WHERE memory_id = #{memoryId}")
    int updateByMemoryId(ChatMemory chatMemory);

    @Delete("DELETE FROM chat_memory WHERE memory_id = #{memoryId}")
    int deleteByMemoryId(String memoryId);
}
