package com.gengyibo.lawsystem.entity.Application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "律师申请信息实体")
public class LawyerApplication {
    private Long id;
    private Long userId;
    private String lawyerName;
    private String avatarUrl;
    private String lawyerIdCard;
    private String lawFirm;
    private String area;
    private Integer practiceYear;
    private String expertise;
    private String introduction;
    private String contactInfo;
    private Integer status;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
    private Long auditorId;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private List<LawyerApplicationExperience> experiences;
}
