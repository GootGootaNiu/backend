package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首页轮播图实体，对应表 t_banner。
 */
@Data
public class BannerEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 标题 */
    private String title;

    /** 副标题 */
    private String subtitle;

    /** 按钮文字 */
    private String buttonText;

    /** 跳转链接 */
    private String linkUrl;

    /** 图片地址 */
    private String imageUrl;

    /** 排序，越小越靠前 */
    private Integer sort;

    /** 状态：1 启用 0 禁用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
