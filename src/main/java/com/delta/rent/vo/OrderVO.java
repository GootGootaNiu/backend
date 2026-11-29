package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单信息返回对象。
 */
@Data
public class OrderVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 订单 ID */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 业务类型 */
    private String type;

    /** 类型中文名 */
    private String typeLabel;

    /** 商品 ID */
    private Long goodsId;

    /** 商品标题 */
    private String goodsTitle;

    /** 买家 ID */
    private Long buyerId;

    /** 买家昵称 */
    private String buyerName;

    /** 供方 ID */
    private Long supplierId;

    /** 供方昵称 */
    private String supplierName;

    /** 数量 */
    private Integer quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 租金/服务费 */
    private BigDecimal rentAmount;

    /** 押金 */
    private BigDecimal depositAmount;

    /** 平台佣金 */
    private BigDecimal commissionAmount;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态 */
    private String status;

    /** 状态中文名 */
    private String statusLabel;

    /** 支付方式 */
    private String payType;

    /** 交付凭证 */
    private String deliveryProof;

    /** 归还凭证 */
    private String returnProof;

    /** 买家备注 */
    private String buyerRemark;

    /** 供方备注 */
    private String supplierRemark;

    /** 关闭原因 */
    private String closeReason;

    /** 支付时间 */
    private LocalDateTime paidAt;

    /** 交付时间 */
    private LocalDateTime deliveredAt;

    /** 完成时间 */
    private LocalDateTime completedAt;

    /** 自动确认时间 */
    private LocalDateTime autoConfirmAt;

    /** 待支付锁单过期时间 */
    private LocalDateTime lockExpireAt;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 当前用户是否可支付 */
    private boolean canPay;

    /** 当前用户是否可交付 */
    private boolean canDeliver;

    /** 当前用户是否可确认完成 */
    private boolean canConfirm;

    /** 当前用户是否可提交归还 */
    private boolean canReturn;

    /** 当前用户是否可申诉 */
    private boolean canAppeal;
}
