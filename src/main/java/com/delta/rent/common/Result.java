package com.delta.rent.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应包装类。
 *
 * <p>所有 Controller 接口统一返回 Result，避免前端处理多种返回结构。</p>
 *
 * @param <T> 业务数据类型
 */
@Data
public class Result<T> implements Serializable {

    /** 序列化版本号 */
    private static final long serialVersionUID = 1L;

    /** 响应码，0 表示成功 */
    private int code;

    /** 响应提示 */
    private String message;

    /** 业务数据 */
    private T data;

    /** 服务端时间戳，便于排查问题 */
    private long timestamp;

    /**
     * 无参构造方法，供 JSON 反序列化使用。
     */
    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（带数据）。
     *
     * @param data 业务数据
     * @param <T>  数据类型
     * @return 统一响应
     */
    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<T>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（无数据）。
     *
     * @return 统一响应
     */
    public static Result<Void> ok() {
        return ok(null);
    }

    /**
     * 失败响应。
     *
     * @param code    响应码
     * @param message 提示信息
     * @param <T>     数据类型
     * @return 统一响应
     */
    public static <T> Result<T> fail(int code, String message) {
        Result<T> result = new Result<T>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 使用枚举返回失败响应。
     *
     * @param resultCode 响应码枚举
     * @param <T>        数据类型
     * @return 统一响应
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }
}
