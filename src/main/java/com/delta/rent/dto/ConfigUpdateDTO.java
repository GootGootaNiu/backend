package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 系统配置修改参数。
 */
@Data
public class ConfigUpdateDTO {

    /** 配置键 */
    @NotBlank(message = "配置键不能为空")
    private String configKey;

    /** 配置值 */
    @NotBlank(message = "配置值不能为空")
    @Size(max = 500, message = "配置值最多 500 个字符")
    private String configValue;
}
