package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 提交申诉请求参数。
 */
@Data
public class AppealCreateDTO {

    /** 订单 ID */
    @NotNull(message = "请选择订单")
    private Long orderId;

    /** 纠纷类型，例如：币没到账、归还失败、代肝未完成 */
    @NotBlank(message = "请选择纠纷类型")
    private String type;

    /** 问题描述 */
    @NotBlank(message = "请填写问题描述")
    @Size(max = 1000, message = "描述最多 1000 个字符")
    private String description;

    /** 证据地址，多个用逗号分隔 */
    private String evidence;
}
