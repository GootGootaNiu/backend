package com.delta.rent.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品列表查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GoodsQueryDTO extends PageQueryDTO {

    /** 商品类型，可为空 */
    private String type;

    /** 关键词，匹配标题/副标题 */
    private String keyword;
}
