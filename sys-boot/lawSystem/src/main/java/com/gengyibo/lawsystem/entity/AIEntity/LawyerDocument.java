package com.gengyibo.lawsystem.entity.AIEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 律师文档实体类
 */
@Data
@Schema(description = "律师文档实体类")
public class LawyerDocument {
    @Schema(description = "主键ID")
    private Long id;
    @Schema(description = "律师ID")
    private String lawyerId;
    @Schema(description = "文件名")
    private String fileName;
    @Schema(description = "文件路径")
    private String filePath;
    @Schema(description = "文件大小")
    private Long fileSize;
    @Schema(description = "文件类型")
    private String contentType;
    @Schema(description = "上传时间")
    private Date uploadTime;
    @Schema(description = "是否删除")
    private Integer isDeleted;
}
