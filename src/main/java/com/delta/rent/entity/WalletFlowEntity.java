package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金流水实体，对应表 t_wallet_flow。
 */
@Data
public class WalletFlowEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 关联订单 ID */
    private Long orderId;

    /** 流水类型 */
    private String type;

    /** 变动金额，正数增加、负数减少 */
    private BigDecimal amount;

    /** 变动后可用余额 */
    private BigDecimal balanceAfter;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 关联订单号（关联查询字段，非表字段） */
    private String orderNo;
}
