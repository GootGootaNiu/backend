package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 钱包信息返回对象。
 */
@Data
public class WalletVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 可用余额 */
    private BigDecimal balance;

    /** 冻结金额 */
    private BigDecimal frozen;

    /** 订单押金冻结 */
    private BigDecimal depositFrozen;

    /** 提现冻结 */
    private BigDecimal withdrawFrozen;

    /** 总资产 = 可用 + 冻结 */
    private BigDecimal total;

    /** 可提现金额（等于可用余额） */
    private BigDecimal withdrawable;
}
