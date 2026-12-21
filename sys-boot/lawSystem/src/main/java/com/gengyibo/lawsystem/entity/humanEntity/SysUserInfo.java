package com.gengyibo.lawsystem.entity.humanEntity;


import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 系统用户信息表 - 律师咨询平台
 * 对应数据库表：sys_user_info
 */
@Slf4j       // 日志注解
@Data        // Lombok 自动生成 getter/setter/toString 等
@Schema(description = "用户信息实体")
public class SysUserInfo {

    @Schema(description = "用户唯一主键 ID")
    private Long id;

    @Schema(description = "用户账户（登录用）")
    private String account;

    @Schema(description = "用户密码（密文存储）")
    private String password;

    @Schema(description = "用户名")
    private String name;

    @Schema(description = "用户头像 URL，默认空字符串")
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

    @Schema(description = "律师详情表 ID，关联 lawyer_detail 表主键，非律师为 NULL")
    private Long lawyerId;

    @Schema(description = "用户注册时间")
    private LocalDateTime registerDate;

    @Schema(description = "数据创建时间")
    private LocalDateTime createTime;

    @Schema(description = "数据更新时间")
    private LocalDateTime updateTime;
}
