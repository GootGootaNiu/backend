package com.delta.rent.service;

import com.delta.rent.dto.LoginDTO;
import com.delta.rent.dto.RegisterDTO;
import com.delta.rent.vo.LoginVO;
import com.delta.rent.vo.UserVO;

/**
 * 认证服务接口。
 */
public interface AuthService {

    /**
     * 登录。
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    LoginVO login(LoginDTO dto);

    /**
     * 注册。
     *
     * @param dto 注册参数
     * @return 登录结果
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 获取当前登录用户。
     *
     * @return 用户信息
     */
    UserVO currentUser();

    /**
     * 退出登录。
     *
     * @param token 登录令牌
     */
    void logout(String token);
}
