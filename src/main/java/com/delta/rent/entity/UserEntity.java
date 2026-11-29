package com.delta.rent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体，对应表 t_user。
 */
@Data
public class UserEntity implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 角色：BUYER/SUPPLIER/ADMIN/CS */
    private String role;

    /** 状态：1 正常，0 封禁 */
    private Integer status;

    /** 实名状态：0 未实名，1 已实名 */
    private Integer realNameStatus;

    /** 头像地址 */
    private String avatar;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
