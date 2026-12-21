package com.gengyibo.lawsystem.dto.regist;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户注册请求")
@Data
public class RegisterDTO {
    
    @Schema(description = "手机号码")
    private String phone;
    
    @Schema(description = "验证码")
    private String code;
    
    @Schema(description = "用户名")
    private String name;
    
    @Schema(description = "密码")
    private String password;
}
