package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 订单交付/归还凭证参数。
 */
@Data
public class OrderProofDTO {

    /** 凭证地址，多个用逗号分隔 */
    @NotBlank(message = "请上传凭证")
    @Size(max = 1000, message = "凭证地址过长")
    private String proof;

    /** 备注 */
    @Size(max = 500, message = "备注最多 500 个字符")
    private String remark;
}
