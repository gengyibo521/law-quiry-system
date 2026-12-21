package com.gengyibo.lawsystem.entity.Application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "律师注销记录实体")
public class LawyerCancelRecord {
    
    @Schema(description = "主键 ID")
    private Long id;
    
    @Schema(description = "用户 ID")
    private Long userId;
    
    @Schema(description = "律师 ID")
    private Integer lawyerId;
    
    @Schema(description = "律师姓名")
    private String lawyerName;
    
    @Schema(description = "所属律所")
    private String lawFirm;
    
    @Schema(description = "地区")
    private String area;
    
    @Schema(description = "擅长领域")
    private String expertise;
    
    @Schema(description = "注销原因")
    private String cancelReason;
    
    @Schema(description = "注销前状态：1-律师")
    private Integer previousStatus;
    
    @Schema(description = "注销后状态：0-普通用户")
    private Integer currentStatus;
    
    @Schema(description = "注销时间")
    private LocalDateTime cancelTime;
    
    @Schema(description = "操作人 ID")
    private Long operatorId;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
