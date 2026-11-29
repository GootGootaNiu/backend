package com.delta.rent.annotation;

import com.delta.rent.enums.UserRole;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解。
 *
 * <p>可以标在 Controller 类或方法上，AuthInterceptor 会校验当前登录用户角色。</p>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /**
     * 允许访问的角色列表。
     *
     * @return 角色数组
     */
    UserRole[] value();
}
