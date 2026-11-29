package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户收款账户，对应表 t_user_account。
 */
@Data
public class UserAccountEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 渠道：ALIPAY/WECHAT */
    private String channel;

    /** 收款人姓名 */
    private String accountName;

    /** 收款账号 */
    private String accountNo;

    /** 收款码 */
    private String qrUrl;

    /** 是否默认：1 是 0 否 */
    private Integer isDefault;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
