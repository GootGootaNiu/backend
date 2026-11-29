package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏实体，对应表 t_favorite。
 */
@Data
public class FavoriteEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 商品 ID */
    private Long goodsId;

    /** 收藏时间 */
    private LocalDateTime createdAt;
}
