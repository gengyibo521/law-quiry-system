package com.gengyibo.lawsystem.entity.AIEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 聊天记忆实体类
 */
@Data
@Schema(description = "聊天记忆实体类")
public class ChatMemory {
    @Schema(description = "聊天记忆ID")
    private Long id;
    @Schema(description = "聊天记忆ID，格式：lawyerId_userId_sessionId")
    private String memoryId; // 聊天记忆ID，格式：lawyerId_userId_sessionId
    @Schema(description = "聊天消息JSON")
    private String messages; // 聊天消息JSON
    @Schema(description = "更新时间")
    private Date updatedAt; // 更新时间
}
