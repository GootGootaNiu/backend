package com.delta.rent.interceptor;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.LoginUser;
import com.delta.rent.common.Result;
import com.delta.rent.common.ResultCode;
import com.delta.rent.common.UserContext;
import com.delta.rent.entity.UserEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.mapper.UserMapper;
import com.delta.rent.service.RedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 登录与角色权限拦截器。
 *
 * <p>流程：解析 token -> 从 Redis 取用户 ID -> 查询用户 -> 放入 UserContext -> 校验 @RequireRole。</p>
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** Redis 服务 */
    @Resource
    private RedisService redisService;

    /** 用户 Mapper */
    @Resource
    private UserMapper userMapper;

    /** JSON 序列化工具 */
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 请求进入 Controller 前执行登录与权限校验。
     *
     * @param request  请求
     * @param response 响应
     * @param handler  处理器
     * @return true 放行
     * @throws Exception 写响应异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String token = resolveToken(request);
        if (token == null || token.length() == 0) {
            writeJson(response, ResultCode.UNAUTHORIZED.getCode(), "请先登录");
            return false;
        }
        String userIdText = redisService.get("login:token:" + token);
        if (userIdText == null || userIdText.length() == 0) {
            writeJson(response, ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
            return false;
        }
        Long userId;
        try {
            userId = Long.valueOf(userIdText);
        } catch (NumberFormatException e) {
            writeJson(response, ResultCode.UNAUTHORIZED.getCode(), "登录状态异常，请重新登录");
            return false;
        }
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            writeJson(response, ResultCode.UNAUTHORIZED.getCode(), "用户不存在");
            return false;
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            writeJson(response, ResultCode.FORBIDDEN.getCode(), "账号已被封禁，请联系客服");
            return false;
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setNickname(user.getNickname());
        loginUser.setRole(user.getRole());
        UserContext.set(loginUser);

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            UserRole[] roles = requireRole.value();
            for (UserRole role : roles) {
                if (role.name().equals(user.getRole())) {
                    return true;
                }
            }
            writeJson(response, ResultCode.FORBIDDEN.getCode(), "没有操作权限");
            return false;
        }
        return true;
    }

    /**
     * 请求结束后清理 ThreadLocal，防止线程池复用导致用户串数据。
     *
     * @param request  请求
     * @param response 响应
     * @param handler  处理器
     * @param ex       异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 从请求头解析 token。
     *
     * @param request 请求
     * @return token，未携带时返回 null
     */
    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        String headerToken = request.getHeader("X-Token");
        if (headerToken != null && headerToken.length() > 0) {
            return headerToken.trim();
        }
        return request.getParameter("token");
    }

    /**
     * 向响应写统一 JSON。
     *
     * @param response 响应
     * @param code     业务码
     * @param message  提示
     * @throws Exception 写响应异常
     */
    private void writeJson(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code == ResultCode.FORBIDDEN.getCode() ? 403 : 401);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write(objectMapper.writeValueAsString(Result.fail(code, message)));
        writer.flush();
    }
}
