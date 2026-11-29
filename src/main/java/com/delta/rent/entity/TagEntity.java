package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品标签实体，对应表 t_tag。
 */
@Data
public class TagEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 标签名称 */
    private String name;

    /** 标签分组：段位/保险/皮肤/特色 */
    private String groupName;

    /** 标签颜色 */
    private String color;

    /** 是否启用：1 启用 0 禁用 */
    private Integer enabled;

    /** 排序 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
