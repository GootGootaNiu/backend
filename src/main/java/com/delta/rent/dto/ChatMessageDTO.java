package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 订单群发消息参数。
 */
@Data
public class ChatMessageDTO {

    /** 消息内容 */
    @NotBlank(message = "消息不能为空")
    @Size(max = 2000, message = "消息最多 2000 个字符")
    private String content;
}
