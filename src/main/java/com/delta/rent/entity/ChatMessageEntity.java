package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单群消息，对应表 t_chat_message。
 */
@Data
public class ChatMessageEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 群 ID */
    private Long groupId;

    /** 发送人 ID，系统消息为空 */
    private Long senderId;

    /** 发送人角色：BUYER/SUPPLIER/ADMIN/SYSTEM */
    private String senderRole;

    /** 消息类型：TEXT/SYSTEM */
    private String msgType;

    /** 消息内容 */
    private String content;

    /** 发送时间 */
    private LocalDateTime createdAt;

    /** 发送人昵称（关联字段） */
    private String senderName;
}
