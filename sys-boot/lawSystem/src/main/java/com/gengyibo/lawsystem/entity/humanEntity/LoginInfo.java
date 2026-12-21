package com.gengyibo.lawsystem.entity.humanEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功结果封装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录成功结果封装类")
public class LoginInfo {
    @Schema(description = "员工ID")
    private Long id;
    @Schema(description = "账户")
    private String account;
    @Schema(description = "姓名")
    private String name;
    @Schema(description = "是否是律师")
    private Integer isLawyer;
    @Schema(description = "律师ID")
    private Long lawyerId;
    @Schema(description = "令牌")
    private String token; //令牌
    @Schema(description = "头像")
    private String avatar; //头像
}
