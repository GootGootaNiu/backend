package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 公共配置返回对象。
 */
@Data
public class ConfigVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 平台抽佣比例（兼容旧字段） */
    private BigDecimal commissionRate;

    /** 售卖抽佣比例 */
    private BigDecimal saleCommissionRate;

    /** 租赁/代肝抽佣比例 */
    private BigDecimal rentCommissionRate;

    /** 自动确认分钟数 */
    private int autoConfirmMinutes;

    /** 待支付锁单分钟数 */
    private int lockMinutes;

    /** 哈夫币兑换比例：1 元 = N 万哈夫币 */
    private BigDecimal exchangeRate;

    /** 哈夫币上架最低数量（万） */
    private long minCoinAmount;

    /** 最低提现金额 */
    private BigDecimal minWithdraw;

    /** 单日提现上限 */
    private BigDecimal dailyWithdrawLimit;

    /** 风险提示文案 */
    private String riskNotice;
}
