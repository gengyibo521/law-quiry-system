package com.gengyibo.lawsystem.entity.firstPage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图片关联实体
 */
@Data
@Schema(description = "图片关联")
public class CaseImages {
    @Schema(description = "图片ID")
    private Long id;

    @Schema(description = "业务类型：help=求助，case=案例")
    private String bizType;

    @Schema(description = "律师情况表对应图片")
    private Long lawyerCasesId;

    @Schema(description = "法律求助表对应图片")
    private Long legalHelpId;

    @Schema(description = "图片原始名称")
    private String imageName;

    @Schema(description = "图片访问地址")
    private String imageUrl;

    @Schema(description = "排序序号")
    private Integer sort;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
