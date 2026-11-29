package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 管理端新增/编辑用户参数。
 */
@Data
public class AdminUserDTO {

    /** 账号 */
    @NotBlank(message = "请输入账号")
    private String username;

    /** 密码，新增必填 */
    private String password;

    /** 昵称 */
    @NotBlank(message = "请输入昵称")
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 角色：BUYER/SUPPLIER/ADMIN/CS */
    private String role;

    /** 状态：1 正常 0 封禁 */
    private Integer status;

    /** 头像 */
    private String avatar;
}
