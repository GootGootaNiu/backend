package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 提现申请参数。
 */
@Data
public class WithdrawDTO {

    /** 提现金额 */
    @NotNull(message = "请输入提现金额")
    @DecimalMin(value = "1.00", message = "提现金额至少 1 元")
    private BigDecimal amount;

    /** 收款账户 ID，优先使用 */
    private Long accountId;

    /** 收款渠道：ALIPAY/WECHAT */
    private String channel;

    /** 收款人姓名（无 accountId 时使用） */
    private String accountName;

    /** 收款账号（无 accountId 时使用） */
    private String account;

    /** 收款码 */
    private String qrUrl;
}
