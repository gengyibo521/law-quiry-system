package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "律师经历创建DTO")
public class LawyerExperienceCreateDTO {
    @Schema(description = "律师ID")
    private Integer lawyerId;
    @Schema(description = "开始时间")
    private String startTime;
    @Schema(description = "结束时间")
    private String endTime;
    @Schema(description = "经历内容")
    private String experienceContent;
}
