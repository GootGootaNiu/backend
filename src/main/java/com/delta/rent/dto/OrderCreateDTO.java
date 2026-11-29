package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 创建订单请求参数。
 */
@Data
public class OrderCreateDTO {

    /** 商品 ID */
    @NotNull(message = "请选择商品")
    private Long goodsId;

    /** 购买数量/份数 */
    @NotNull(message = "请输入数量")
    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;

    /** 租期选项，仅出租类业务使用，例如：3小时 */
    private String durationOption;

    /** 买家备注 */
    @Size(max = 500, message = "备注最多 500 个字符")
    private String remark;

    /** 防重复提交请求号，前端每次下单生成一个 UUID */
    @NotBlank(message = "请求号不能为空")
    private String requestId;
}
