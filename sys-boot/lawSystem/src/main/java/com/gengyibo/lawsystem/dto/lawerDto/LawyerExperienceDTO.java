package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "律师经历信息")
public class LawyerExperienceDTO {
    @Schema(description = "经历经历ID")
    private Integer id;
    @Schema(description = "律师ID")
    private Integer lawyerId;
    @Schema(description = "开始时间")
    private LocalDate startTime;
    @Schema(description = "结束时间")
    private LocalDate endTime;
    @Schema(description = "经历内容")
    private String experienceContent;
}
