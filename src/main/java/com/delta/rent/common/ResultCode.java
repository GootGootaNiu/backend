package com.delta.rent.common;

/**
 * 统一响应码枚举。
 *
 * <p>约定：0 表示成功，非 0 表示失败。前端根据 code 做统一处理。</p>
 */
public enum ResultCode {

    /** 请求成功 */
    SUCCESS(0, "操作成功"),
    /** 参数校验失败 */
    PARAM_ERROR(400, "参数不正确"),
    /** 未登录或登录已过期 */
    UNAUTHORIZED(401, "请先登录"),
    /** 无权限访问 */
    FORBIDDEN(403, "没有操作权限"),
    /** 资源不存在 */
    NOT_FOUND(404, "请求的资源不存在"),
    /** 业务异常 */
    BUSINESS_ERROR(500, "业务处理失败"),
    /** 系统异常 */
    SYSTEM_ERROR(999, "系统繁忙，请稍后再试");

    /** 响应码 */
    private final int code;

    /** 响应描述 */
    private final String message;

    /**
     * 构造方法。
     *
     * @param code    响应码
     * @param message 响应描述
     */
    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取响应码。
     *
     * @return 响应码
     */
    public int getCode() {
        return code;
    }

    /**
     * 获取响应描述。
     *
     * @return 响应描述
     */
    public String getMessage() {
        return message;
    }
}
