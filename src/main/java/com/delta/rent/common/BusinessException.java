package com.delta.rent.common;

/**
 * 业务异常。
 *
 * <p>Service 层遇到可预期的业务错误时抛出该异常，由全局异常处理器统一转换为 Result。</p>
 */
public class BusinessException extends RuntimeException {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 业务错误码 */
    private final int code;

    /**
     * 使用默认业务错误码构造异常。
     *
     * @param message 错误提示
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR.getCode();
    }

    /**
     * 使用指定错误码构造异常。
     *
     * @param code    错误码
     * @param message 错误提示
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 获取业务错误码。
     *
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}
