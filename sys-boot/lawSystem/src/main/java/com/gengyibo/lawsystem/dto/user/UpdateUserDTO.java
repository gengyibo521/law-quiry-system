package com.gengyibo.lawsystem.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "用户信息更新 DTO")
@Data
public class UpdateUserDTO {

    @Schema(description = "用户 ID", required = true)
    private Long id;

    @Schema(description = "用户账户（登录用）")
    private String account;

    @Schema(description = "用户密码（密文存储）")
    private String password;

    @Schema(description = "用户名")
    private String name;

    @Schema(description = "用户头像 URL")
    private String avatar;

    @Schema(description = "累计咨询次数")
    private Integer totalConsultations;

    @Schema(description = "咨询解决率（百分比，0-100）")
    private Integer successRate;

    @Schema(description = "关注律师数量")
    private Integer followingLawyers;

    @Schema(description = "手机号码")
    private String phone;

    @Schema(description = "用户邮箱")
    private String email;

    @Schema(description = "所在地区（省/市/区）")
    private String location;

    @Schema(description = "用户角色：0-普通用户，1-律师")
    private Integer isLawyer;

    @Schema(description = "律师详情表 ID")
    private Long lawyerId;

    @Schema(description = "用户注册时间")
    private LocalDateTime registerDate;
}
