package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单专属会话群，对应表 t_chat_group。
 *
 * <p>一个订单只允许有一个群；群关闭后聊天记录永久保留。</p>
 */
@Data
public class ChatGroupEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 买家 ID */
    private Long buyerId;

    /** 供方 ID */
    private Long supplierId;

    /** 状态：OPEN/CLOSED/ARBITRATION */
    private String status;

    /** 关闭原因 */
    private String closeReason;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 关闭时间 */
    private LocalDateTime closedAt;

    /** 重开时间 */
    private LocalDateTime reopenedAt;

    /** 商品标题（关联字段） */
    private String goodsTitle;

    /** 群成员数量（关联字段） */
    private Integer memberCount;

    /** 最后一条消息（关联字段） */
    private String lastMessage;

    /** 未读消息数（关联字段） */
    private Integer unreadCount;
}
