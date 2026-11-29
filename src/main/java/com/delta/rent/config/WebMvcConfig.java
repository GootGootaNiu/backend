package com.delta.rent.config;

import com.delta.rent.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Web MVC 配置：登录拦截、跨域、上传文件静态访问。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 登录拦截器 */
    @Resource
    private AuthInterceptor authInterceptor;

    /** 本地上传目录 */
    @Value("${app.upload-dir}")
    private String uploadDir;

    /**
     * 注册登录拦截器，并放行公开接口。
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/goods/list",
                        "/api/goods/detail/**",
                        "/api/tags",
                        "/api/banners",
                        "/api/config/public",
                        "/api/files/preview/**",
                        "/api/wallet/alipay/notify",
                        "/api/wallet/alipay/return"
                );
    }

    /**
     * 配置跨域，允许本地 Vite 开发服务器访问。
     *
     * @param registry 跨域注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 把本地上传目录映射为 /uploads/**，模拟 OSS 访问地址。
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + uploadDir + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
