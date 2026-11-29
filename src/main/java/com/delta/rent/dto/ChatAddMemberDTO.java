package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理员拉人进群参数。
 */
@Data
public class ChatAddMemberDTO {

    /** 目标用户 ID，仅允许管理员/客服 */
    @NotNull(message = "请选择要拉入的用户")
    private Long userId;
}
