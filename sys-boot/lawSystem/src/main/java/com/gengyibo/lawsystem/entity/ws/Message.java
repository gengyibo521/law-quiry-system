package com.gengyibo.lawsystem.entity.ws;

import lombok.Data;

/**
 * 用于封装浏览器发送给服务端的消息数据
 */
@Data
public class Message {
    private Long userId;
    private String message;
}
