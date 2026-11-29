package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包实体，对应表 t_wallet。
 */
@Data
public class WalletEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 可用余额 */
    private BigDecimal balance;

    /** 冻结金额（担保中） */
    private BigDecimal frozen;

    /** 订单押金冻结 */
    private BigDecimal depositFrozen;

    /** 提现冻结 */
    private BigDecimal withdrawFrozen;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
