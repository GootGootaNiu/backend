package com.delta.rent.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.Set;

/**
 * 全局异常处理器。
 *
 * <p>统一把异常转换成 Result，避免前端看到堆栈信息。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    /**
     * 处理业务异常。
     *
     * @param e 业务异常
     * @return 统一失败响应
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理 @RequestBody 参数校验失败。
     *
     * @param e 参数校验异常
     * @return 统一失败响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), buildFieldError(e.getBindingResult().getFieldErrors()));
    }

    /**
     * 处理表单绑定校验失败。
     *
     * @param e 绑定异常
     * @return 统一失败响应
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), buildFieldError(e.getBindingResult().getFieldErrors()));
    }

    /**
     * 处理单个参数校验失败。
     *
     * @param e 约束校验异常
     * @return 统一失败响应
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException e) {
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        StringBuilder builder = new StringBuilder();
        for (ConstraintViolation<?> violation : violations) {
            if (builder.length() > 0) {
                builder.append("；");
            }
            builder.append(violation.getMessage());
        }
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), builder.toString());
    }

    /**
     * 兜底处理未知异常。
     *
     * @param e 异常
     * @return 统一失败响应
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }

    /**
     * 拼接字段校验错误信息。
     *
     * @param fieldErrors 字段错误列表
     * @return 错误提示
     */
    private String buildFieldError(List<FieldError> fieldErrors) {
        StringBuilder builder = new StringBuilder();
        for (FieldError error : fieldErrors) {
            if (builder.length() > 0) {
                builder.append("；");
            }
            builder.append(error.getDefaultMessage());
        }
        if (builder.length() == 0) {
            return ResultCode.PARAM_ERROR.getMessage();
        }
        return builder.toString();
    }
}
