package com.gengyibo.lawsystem.dto.regist;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "短信验证码请求")
@Data
public class SmsCodeDTO {
    
    @Schema(description = "手机号码")
    private String phone;
}
