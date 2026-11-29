package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息返回对象。
 */
@Data
public class UserVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 用户 ID */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 角色编码 */
    private String role;

    /** 角色中文名 */
    private String roleLabel;

    /** 状态：1 正常，0 封禁 */
    private Integer status;

    /** 实名状态 */
    private Integer realNameStatus;

    /** 头像 */
    private String avatar;

    /** 注册时间 */
    private LocalDateTime createdAt;
}
