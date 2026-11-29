package com.delta.rent.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 注册请求参数。
 */
@Data
public class RegisterDTO {

    /** 登录账号 */
    @NotBlank(message = "请输入账号")
    @Size(min = 4, max = 20, message = "账号长度需为 4-20 位")
    private String username;

    /** 登录密码 */
    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 20, message = "密码长度需为 6-20 位")
    private String password;

    /** 昵称 */
    @NotBlank(message = "请输入昵称")
    @Size(max = 20, message = "昵称最多 20 个字符")
    private String nickname;

    /** 手机号 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 注册角色：BUYER 或 SUPPLIER */
    @Pattern(regexp = "BUYER|SUPPLIER", message = "注册角色只能是 BUYER 或 SUPPLIER")
    private String role;
}
