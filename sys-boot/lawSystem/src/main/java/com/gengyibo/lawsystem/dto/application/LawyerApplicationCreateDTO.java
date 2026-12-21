package com.gengyibo.lawsystem.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;


/**
 * 律师入驻申请创建DTO
 *
 * @author your name
 * @date 2026-03-23
 */
@Data
@Schema(description = "律师入驻申请创建请求参数")
public class LawyerApplicationCreateDTO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @Schema(description = "律师姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String lawyerName;

    @Schema(description = "头像URL", example = "https://xxx.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "律师身份证号", requiredMode = Schema.RequiredMode.REQUIRED, example = "110101199003074567")
    private String lawyerIdCard;

    @Schema(description = "所属律所", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京京师律师事务所")
    private String lawFirm;

    @Schema(description = "执业地区", example = "北京市朝阳区")
    private String area;

    @Schema(description = "执业年限", example = "5")
    private Integer practiceYear;

    @Schema(description = "擅长领域", example = "婚姻家庭、交通事故、劳动纠纷")
    private String expertise;

    @Schema(description = "个人简介", example = "5年执业经验，专注于民商事法律事务")
    private String introduction;

    @Schema(description = "联系方式", example = "13800000000")
    private String contactInfo;

    @Schema(description = "执业经历列表")
    private List<ExperienceDTO> experiences;

    /**
     * 执业经历DTO
     */
    @Data
    @Schema(description = "律师执业经历信息")
    public static class ExperienceDTO {

        @Schema(description = "开始时间", example = "2021-03-01")
        private LocalDate startTime;

        @Schema(description = "结束时间", example = "2026-03-01")
        private LocalDate endTime;

        @Schema(description = "经历内容", example = "在XX律师事务所担任专职律师")
        private String experienceContent;
    }
}
