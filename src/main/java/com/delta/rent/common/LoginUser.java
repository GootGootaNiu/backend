package com.delta.rent.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 当前登录用户信息。
 *
 * <p>由 AuthInterceptor 解析 token 后放入 UserContext，供 Service/Controller 使用。</p>
 */
@Data
public class LoginUser implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 用户 ID */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 角色：BUYER/SUPPLIER/ADMIN/CS */
    private String role;
}
