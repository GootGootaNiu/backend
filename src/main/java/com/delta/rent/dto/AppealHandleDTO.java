package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 管理员仲裁请求参数。
 */
@Data
public class AppealHandleDTO {

    /** 裁决结果：REFUND_BUYER 退款给买家，PAY_SUPPLIER 结算给供方 */
    @NotBlank(message = "请选择裁决结果")
    private String decision;

    /** 仲裁说明 */
    @NotBlank(message = "请填写仲裁说明")
    @Size(max = 500, message = "仲裁说明最多 500 个字符")
    private String result;
}
