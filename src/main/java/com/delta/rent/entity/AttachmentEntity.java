package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 附件实体，对应表 t_attachment。
 */
@Data
public class AttachmentEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 业务类型：GOODS/ORDER/APPEAL */
    private String bizType;

    /** 业务 ID */
    private Long bizId;

    /** 原始文件名 */
    private String fileName;

    /** 访问 URL */
    private String fileUrl;

    /** 文件类型：IMAGE/VIDEO */
    private String fileType;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 上传人 ID */
    private Long uploaderId;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
