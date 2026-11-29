package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请返回对象。
 */
@Data
public class WithdrawVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 提现 ID */
    private Long id;

    /** 申请人 ID */
    private Long userId;

    /** 申请人昵称 */
    private String userName;

    /** 申请金额 */
    private BigDecimal amount;

    /** 手续费 */
    private BigDecimal fee;

    /** 实际到账 */
    private BigDecimal actualAmount;

    /** 收款人姓名 */
    private String accountName;

    /** 收款账号 */
    private String account;

    /** 收款渠道 */
    private String channel;

    /** 收款码 */
    private String qrUrl;

    /** 状态 */
    private String status;

    /** 状态中文名 */
    private String statusLabel;

    /** 转账单号 */
    private String transferNo;

    /** 打款凭证 */
    private String payVoucher;

    /** 审核备注 */
    private String remark;

    /** 申请时间 */
    private LocalDateTime createdAt;

    /** 处理时间 */
    private LocalDateTime handledAt;
}
