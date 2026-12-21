package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "条件查询律师与用户的咨询记录DTO")
public class GetAppliesByDTO {
    @Schema(description = "律师的用户ID")
    private Integer lawyerUserId;
    @Schema(description = "律师的ID")
    private Integer lawyerId;
    @Schema(description = "是否公共咨询申请，false：私有咨询申请，true：公共咨询申请")
    private Boolean isPublicHelp;
    @Schema(description = "用户的用户ID")
    private Integer userId;
    @Schema(description = "咨询记录状态，1：待解决，2：已拒绝，3：待接单，4：已取消")
    private Integer applyStatus;
    @Schema(description = "是否解决，0：未解决，1：已解决")
    private Integer isResolved;
   }
