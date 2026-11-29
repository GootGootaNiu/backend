package com.delta.rent.dto;

import lombok.Data;

/**
 * 支付方式参数。
 */
@Data
public class PayDTO {

    /** 支付方式：BALANCE/ALIPAY，默认 BALANCE */
    private String payType;
}
