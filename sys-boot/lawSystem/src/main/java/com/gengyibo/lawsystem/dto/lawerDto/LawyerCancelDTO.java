package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "律师注销请求 DTO")
public class LawyerCancelDTO {
    
    @Schema(description = "用户 ID", required = true)
    private Long userId;
    
    @Schema(description = "律师 ID", required = true)
    private Integer lawyerId;
    
    @Schema(description = "注销原因（可选）")
    private String reason;
}
