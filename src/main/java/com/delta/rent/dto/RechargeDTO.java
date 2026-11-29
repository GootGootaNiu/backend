package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 充值参数（演示环境为模拟充值）。
 */
@Data
public class RechargeDTO {

    /** 充值金额 */
    @NotNull(message = "请输入充值金额")
    @DecimalMin(value = "1.00", message = "充值金额至少 1 元")
    private BigDecimal amount;

    /** 备注 */
    private String remark;

    /** 支付方式：ALIPAY/WECHAT */
    private String method;

    /** 转账截图 */
    private String screenshot;

    /** 转账备注码 */
    private String remarkCode;
}
