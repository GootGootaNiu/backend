package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统配置实体，对应表 t_config。
 */
@Data
public class SysConfigEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 配置键 */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 说明 */
    private String remark;
}
