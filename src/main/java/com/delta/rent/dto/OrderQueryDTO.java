package com.delta.rent.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单列表查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQueryDTO extends PageQueryDTO {

    /** 订单状态，可为空 */
    private String status;

    /** 业务类型，可为空 */
    private String type;

    /** 订单号/商品标题关键词 */
    private String keyword;

    /** 买家 ID，管理员查询时可指定 */
    private Long buyerId;

    /** 供方 ID，管理员查询时可指定 */
    private Long supplierId;
}
