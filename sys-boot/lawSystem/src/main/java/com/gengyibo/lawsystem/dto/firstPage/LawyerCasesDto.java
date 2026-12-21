package com.gengyibo.lawsystem.dto.firstPage;

import com.gengyibo.lawsystem.entity.firstPage.CaseImages;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 律师案例实体
 */
@Data
@Schema(description = "律师案例")
public class LawyerCasesDto {
    @Schema(description = "案例ID")
    private Long id;

    @Schema(description = "发布律师 ID")
    private Long lawyerId;

    @Schema(description = "对应律师的用户 id")
    private Long sysUserInfoId;

    @Schema(description = "案例类型")
    private String caseType;

    @Schema(description = "案例标题")
    private String title;

    @Schema(description = "案例详情描述")
    private String description;

    @Schema(description = "案件处理结果")
    private String result;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "案例图片")
    private List<CaseImages> images;

    @Schema(description = "页码", example = "1")
    private Integer pageNum;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize;

    @Schema(description = "搜索关键词")
    private String keyword;
}
