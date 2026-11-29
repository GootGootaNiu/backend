package com.delta.rent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录成功返回对象。
 */
@Data
public class LoginVO implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 登录令牌 */
    private String token;

    /** 用户信息 */
    private UserVO user;
}
