package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 财务打款参数。
 */
@Data
public class WithdrawPayDTO {

    /** 转账单号 */
    @NotBlank(message = "请输入转账单号")
    private String transferNo;

    /** 打款凭证 */
    private String voucher;

    /** 备注 */
    private String remark;
}
