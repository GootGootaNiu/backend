package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户封禁/解封参数。
 */
@Data
public class UserStatusDTO {

    /** 状态：1 正常，0 封禁 */
    @NotNull(message = "请选择状态")
    private Integer status;
}
