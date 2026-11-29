package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录，对应表 t_recharge。
 */
@Data
public class RechargeEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 充值金额 */
    private BigDecimal amount;

    /** 支付方式：ALIPAY/WECHAT */
    private String method;

    /** 转账备注码 */
    private String remarkCode;

    /** 转账截图 */
    private String screenshot;

    /** 状态：PENDING/APPROVED/REJECTED */
    private String status;

    /** 审核管理员 */
    private Long reviewAdminId;

    /** 审核时间 */
    private LocalDateTime reviewAt;

    /** 驳回原因 */
    private String rejectReason;

    /** 支付宝交易号 */
    private String alipayTradeNo;

    /** 异步回调时间 */
    private LocalDateTime notifyTime;

    /** 支付宝收银台地址（非表字段） */
    private String payUrl;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 申请人昵称（关联查询字段） */
    private String userName;
}
