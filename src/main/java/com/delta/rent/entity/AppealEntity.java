package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 申诉工单实体，对应表 t_appeal。
 */
@Data
public class AppealEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 发起人 ID */
    private Long userId;

    /** 纠纷类型 */
    private String type;

    /** 问题描述 */
    private String description;

    /** 证据 URL，多个用逗号分隔 */
    private String evidence;

    /** 状态：PENDING/HANDLED */
    private String status;

    /** 处理管理员 ID */
    private Long adminId;

    /** 仲裁结果 */
    private String result;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 处理时间 */
    private LocalDateTime handledAt;

    /** 订单号（关联查询字段，非表字段） */
    private String orderNo;

    /** 发起人昵称（关联查询字段，非表字段） */
    private String userName;
}
