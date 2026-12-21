package com.gengyibo.lawsystem.dto.application;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LawyerApplicationRecordDTO {
    private Long id;
    private String lawyerName;
    private String lawFirm;
    private Integer practiceYear;
    private String expertise;
    private Integer status;
    private LocalDateTime createTime;
    private String rejectReason;
}
