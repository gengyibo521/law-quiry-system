package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 律师查询条件 DTO
 */
@Data
@Schema(description = "律师分页查询条件")
public class LawyerQueryDTO {

    @Schema(description = "页码", example = "1", defaultValue = "1")
    private Integer page = 1;

    @Schema(description = "每页条数", example = "10", defaultValue = "10")
    private Integer size = 10;

    @Schema(description = "执业地区", example = "北京市朝阳区")
    private String area;

    @Schema(description = "擅长领域", example = "婚姻家庭、交通事故")
    private String expertise;

    @Schema(description = "律所名称", example = "北京京师律师事务所")
    private String lawFirm;

    @Schema(description = "排序字段", example = "practiceYear、rating、reviewCount")
    private String sortField;

    @Schema(description = "排序方式", example = "asc/desc", defaultValue = "desc")
    private String sortType = "desc";
}
