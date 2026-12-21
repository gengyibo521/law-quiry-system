package com.gengyibo.lawsystem.entity.AIEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "提交的参数")
public class ChatForm {
    @Schema(description = "聊天记忆ID，格式：lawyerId_userId_sessionId")
    private String memoryId; // 聊天记忆ID，格式：lawyerId_userId_sessionId
    @Schema(description = "用户问题")
    private String message; // 用户问题
    @Schema(description = "律师ID（租户标识）")
    private String lawyerId; // 新增：绑定租户
}
