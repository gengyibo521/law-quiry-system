package com.gengyibo.lawsystem.dto.firstPage;

import com.gengyibo.lawsystem.entity.firstPage.CaseImages;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户咨询申请实体
 */
@Data
@Schema(description = "用户咨询申请DTO")
public class UserConsultApplyDto {
    @Schema(description = "咨询申请ID")
    private Long id;

    @Schema(description = "关联sys_user_info用户ID")
    private Long userId;

    @Schema(description = "关联lawyer_detail律师ID")
    private Integer lawyerId;

    @Schema(description = "咨询类型：劳动纠纷/合同纠纷等")
    private String consultType;

    @Schema(description = "咨询标题")
    private String title;

    @Schema(description = "问题描述详情")
    private String description;

    @Schema(description = "申请提交时间")
    private LocalDateTime applyTime;

    @Schema(description = "申请状态：1-已接受，2-已拒绝，3-待接单,4-已取消")
    private Integer applyStatus;

    @Schema(description = "申请状态文本")
    private String applyStatusText;

    @Schema(description = "律师回复内容")
    private String responseContent;

    @Schema(description = "律师回复时间")
    private LocalDateTime responseTime;

    @Schema(description = "是否解决：0-未解决，1-已解决")
    private Integer isResolved;

    @Schema(description = "数据创建时间")
    private LocalDateTime createTime;

    @Schema(description = "数据更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "律师的用户id")
    private Integer lawyerUserId;

    @Schema(description = "是否是公共的咨询申请：0-否，1-是")
    private Integer isPublicHelp;

    @Schema(description = "图片URL列表")
    private List<CaseImages> images;
}
