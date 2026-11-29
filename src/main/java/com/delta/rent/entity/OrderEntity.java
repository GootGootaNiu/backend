package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，对应表 t_order。
 */
@Data
public class OrderEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 业务类型：COIN_SALE/MISSION/BOOST/ACCOUNT_RENT */
    private String type;

    /** 商品 ID */
    private Long goodsId;

    /** 商品标题快照 */
    private String goodsTitle;

    /** 买家 ID */
    private Long buyerId;

    /** 供方 ID */
    private Long supplierId;

    /** 数量/时长数 */
    private Integer quantity;

    /** 成交单价快照 */
    private BigDecimal unitPrice;

    /** 租金/服务费金额 */
    private BigDecimal rentAmount;

    /** 押金金额 */
    private BigDecimal depositAmount;

    /** 抽佣比例 */
    private BigDecimal commissionRate;

    /** 平台佣金 */
    private BigDecimal commissionAmount;

    /** 买家应付总额 */
    private BigDecimal totalAmount;

    /** 订单状态 */
    private String status;

    /** 支付方式：BALANCE/ALIPAY */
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

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 买家昵称（关联查询字段，非表字段） */
    private String buyerName;

    /** 供方昵称（关联查询字段，非表字段） */
    private String supplierName;
}
