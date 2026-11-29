package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 申诉工单返回对象。
 */
@Data
public class AppealVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 申诉 ID */
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 发起人 ID */
    private Long userId;

    /** 发起人昵称 */
    private String userName;

    /** 纠纷类型 */
    private String type;

    /** 问题描述 */
    private String description;

    /** 证据 */
    private String evidence;

    /** 状态 */
    private String status;

    /** 状态中文名 */
    private String statusLabel;

    /** 仲裁结果 */
    private String result;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 处理时间 */
    private LocalDateTime handledAt;
}
