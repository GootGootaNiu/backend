package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理员操作审计日志，对应表 t_audit_log。
 */
@Data
public class AuditLogEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 操作管理员 ID */
    private Long adminId;

    /** 操作动作 */
    private String action;

    /** 目标类型：GOODS/ORDER/CHAT/WITHDRAW/CONFIG/TAG/USER */
    private String targetType;

    /** 目标 ID */
    private Long targetId;

    /** 操作前值 */
    private String beforeValue;

    /** 操作后值 */
    private String afterValue;

    /** 操作时间 */
    private LocalDateTime createdAt;

    /** 管理员昵称（关联字段） */
    private String adminName;
}
