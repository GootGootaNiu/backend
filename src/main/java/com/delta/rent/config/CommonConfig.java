package com.delta.rent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 公共 Bean 配置。
 */
@Configuration
public class CommonConfig {

    /**
     * 密码加密器。
     *
     * <p>使用 BCrypt，数据库中不保存明文密码。</p>
     *
     * @return 密码加密器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
