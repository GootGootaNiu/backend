package com.delta.rent.common;

/**
 * 当前请求的用户上下文。
 *
 * <p>使用 ThreadLocal 保存登录用户，请求结束后必须清理，避免线程池串数据。</p>
 */
public final class UserContext {

    /** 保存当前线程登录用户的 ThreadLocal */
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<LoginUser>();

    /**
     * 私有构造方法，禁止实例化工具类。
     */
    private UserContext() {
    }

    /**
     * 设置当前登录用户。
     *
     * @param user 登录用户
     */
    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    /**
     * 获取当前登录用户。
     *
     * @return 登录用户，未登录时为 null
     */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * 获取当前登录用户 ID。
     *
     * @return 用户 ID，未登录时抛出业务异常
     */
    public static Long requireUserId() {
        LoginUser user = HOLDER.get();
        if (user == null || user.getId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
        }
        return user.getId();
    }

    /**
     * 获取当前登录用户角色。
     *
     * @return 角色字符串
     */
    public static String requireRole() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
        }
        return user.getRole();
    }

    /**
     * 清理当前线程的用户上下文。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
