package com.gengyibo.lawsystem.entity.AIEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "律师系统提示")
public class LawyerSystemPrompt {
    @Schema(description = "主键ID")
    private Long id;
    @Schema(description = "律师ID")
    private String lawyerId;
    @Schema(description = "系统提示")
    private String systemPrompt;
    @Schema(description = "是否默认")
    private Boolean isDefault;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    @Schema(description = "是否删除")
    private Boolean isDeleted;
}
