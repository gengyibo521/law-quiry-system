package com.gengyibo.lawsystem.entity.humanEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 律师详情信息
 */
@Data
@Schema(description = "律师详情信息")
public class LawyerDetail {

    @Schema(description = "律师ID", example = "1001")
    private Integer id;

    @Schema(description = "律师姓名", example = "张三")
    private String lawyerName;

    @Schema(description = "头像URL", example = "https://xxx.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "律师身份证号", example = "110101199003074567")
    private String lawyerIdCard;

    @Schema(description = "所属律所", example = "北京京师律师事务所")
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

    @Schema(description = "评分", example = "4.9")
    private BigDecimal rating;

    @Schema(description = "评价数量", example = "128")
    private Integer reviewCount;

    @Schema(description = "关联用户ID", example = "2001")
    private Long userId;

    @Schema(description = "执业经历列表")
    private List<LawyerExperience> experience;
}
