package com.delta.rent.service.impl;

import com.delta.rent.common.BusinessException;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.LoginDTO;
import com.delta.rent.dto.RegisterDTO;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.entity.WalletEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.mapper.WalletMapper;
import com.delta.rent.service.AuthService;
import com.delta.rent.service.RedisService;
import com.delta.rent.vo.LoginVO;
import com.delta.rent.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * 认证服务实现。
 */
@Service
public class AuthServiceImpl implements AuthService {

    /** 登录令牌有效期：7 天 */
    private static final long TOKEN_EXPIRE_SECONDS = 7L * 24L * 60L * 60L;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** 钱包 Mapper */
    @Resource
    private WalletMapper walletMapper;

    /** 密码加密器 */
    @Resource
    private PasswordEncoder passwordEncoder;

    /** Redis 服务 */
    @Resource
    private RedisService redisService;

    /**
     * 登录：校验账号密码，生成 token 写入 Redis。
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        UserEntity user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被封禁，请联系客服");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        redisService.set("login:token:" + token, String.valueOf(user.getId()), TOKEN_EXPIRE_SECONDS);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(toVO(user));
        return vo;
    }

    /**
     * 注册：默认注册为买家，也允许注册为供方。
     *
     * @param dto 注册参数
     * @return 登录结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        UserEntity exists = userMapper.selectByUsername(dto.getUsername());
        if (exists != null) {
            throw new BusinessException("账号已存在");
        }
        String role = dto.getRole();
        if (role == null || role.length() == 0) {
            role = UserRole.BUYER.name();
        }
        if (!UserRole.BUYER.name().equals(role) && !UserRole.SUPPLIER.name().equals(role)) {
            throw new BusinessException("注册角色不合法");
        }
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRole(role);
        user.setStatus(1);
        user.setRealNameStatus(0);
        user.setAvatar("");
        userMapper.insert(user);

        WalletEntity wallet = new WalletEntity();
        wallet.setUserId(user.getId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozen(BigDecimal.ZERO);
        wallet.setDepositFrozen(BigDecimal.ZERO);
        wallet.setWithdrawFrozen(BigDecimal.ZERO);
        walletMapper.insert(wallet);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(dto.getUsername());
        loginDTO.setPassword(dto.getPassword());
        return login(loginDTO);
    }

    /**
     * 获取当前登录用户。
     *
     * @return 用户信息
     */
    @Override
    public UserVO currentUser() {
        UserEntity user = userMapper.selectById(UserContext.requireUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return toVO(user);
    }

    /**
     * 退出登录，删除 Redis token。
     *
     * @param token 登录令牌
     */
    @Override
    public void logout(String token) {
        if (token != null && token.length() > 0) {
            redisService.delete("login:token:" + token);
        }
    }

    /**
     * 用户实体转 VO，并补充角色中文名。
     *
     * @param user 用户实体
     * @return 用户 VO
     */
    private UserVO toVO(UserEntity user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoleLabel(labelOfRole(user.getRole()));
        return vo;
    }

    /**
     * 获取角色中文名。
     *
     * @param role 角色编码
     * @return 中文名
     */
    private String labelOfRole(String role) {
        try {
            return UserRole.valueOf(role).getLabel();
        } catch (Exception e) {
            return role;
        }
    }
}
