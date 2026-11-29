package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金流水返回对象。
 */
@Data
public class WalletFlowVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 流水 ID */
    private Long id;

    /** 关联订单 ID */
    private Long orderId;

    /** 关联订单号 */
    private String orderNo;

    /** 流水类型 */
    private String type;

    /** 类型中文名 */
    private String typeLabel;

    /** 变动金额 */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balanceAfter;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
