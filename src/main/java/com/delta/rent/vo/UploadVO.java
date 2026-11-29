package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传返回对象。
 */
@Data
public class UploadVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 访问 URL */
    private String url;

    /** 原始文件名 */
    private String fileName;

    /** 文件类型：IMAGE/VIDEO */
    private String fileType;

    /** 文件大小（字节） */
    private Long fileSize;
}
