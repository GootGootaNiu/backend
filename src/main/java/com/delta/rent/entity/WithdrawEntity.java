package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请实体，对应表 t_withdraw。
 */
@Data
public class WithdrawEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 申请人 ID */
    private Long userId;

    /** 申请提现金额 */
    private BigDecimal amount;

    /** 手续费 */
    private BigDecimal fee;

    /** 实际到账金额 */
    private BigDecimal actualAmount;

    /** 收款人姓名 */
    private String accountName;

    /** 收款账号 */
    private String account;

    /** 收款渠道：ALIPAY/WECHAT */
    private String channel;

    /** 收款码 */
    private String qrUrl;

    /** 状态：PENDING/REVIEWED/APPROVED/REJECTED */
    private String status;

    /** 初审管理员 ID */
    private Long reviewAdminId;

    /** 初审时间 */
    private LocalDateTime reviewAt;

    /** 打款管理员 ID */
    private Long payAdminId;

    /** 打款时间 */
    private LocalDateTime payAt;

    /** 转账单号 */
    private String transferNo;

    /** 打款凭证 */
    private String payVoucher;

    /** 审核管理员 ID */
    private Long adminId;

    /** 审核备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 处理时间 */
    private LocalDateTime handledAt;

    /** 申请人昵称（关联查询字段，非表字段） */
    private String userName;
}
