package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 站内通知，对应表 t_notification。
 */
@Data
public class NotificationEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 接收用户 ID */
    private Long userId;

    /** 类型：ORDER/CHAT/WITHDRAW/GOODS/APPEAL/SYSTEM */
    private String type;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 关联业务 ID */
    private Long bizId;

    /** 是否已读：0 未读 1 已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
