package com.delta.rent.controller;

import com.delta.rent.common.Result;
import com.delta.rent.dto.LoginDTO;
import com.delta.rent.dto.RegisterDTO;
import com.delta.rent.service.AuthService;
import com.delta.rent.vo.LoginVO;
import com.delta.rent.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 认证接口：登录、注册、当前用户、退出。
 */
@Api(tags = "01-认证")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 认证服务 */
    @Resource
    private AuthService authService;

    /**
     * 登录。
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    /**
     * 注册。
     *
     * @param dto 注册参数
     * @return 登录结果
     */
    @ApiOperation("注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    /**
     * 获取当前登录用户。
     *
     * @return 用户信息
     */
    @ApiOperation("当前用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser());
    }

    /**
     * 退出登录。
     *
     * @param authorization 请求头
     * @return 操作结果
     */
    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        }
        authService.logout(token);
        return Result.ok();
    }
}
