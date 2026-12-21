package com.gengyibo.lawsystem.entity.Application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "律师申请经验")
public class LawyerApplicationExperience {
    private Long id;
    private Long applicationId;
    private LocalDate startTime;
    private LocalDate endTime;
    private String experienceContent;
    private LocalDateTime createTime;
}
