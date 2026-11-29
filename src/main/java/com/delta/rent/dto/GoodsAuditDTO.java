package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 商品审核参数。
 */
@Data
public class GoodsAuditDTO {

    /** 是否通过 */
    @NotNull(message = "请选择审核结果")
    private Boolean pass;

    /** 审核备注 */
    @Size(max = 255, message = "审核备注最多 255 个字符")
    private String remark;
}
