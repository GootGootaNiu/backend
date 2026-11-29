package com.delta.rent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

/**
 * Knife4j / Swagger 接口文档配置。
 *
 * <p>启动后访问：http://127.0.0.1:8080/doc.html</p>
 */
@Configuration
@EnableSwagger2WebMvc
public class Knife4jConfig {

    /**
     * 构建接口文档 Docket。
     *
     * @return Docket 实例
     */
    @Bean
    public Docket defaultApi() {
        ApiInfo apiInfo = new ApiInfoBuilder()
                .title("三角洲租赁担保平台 API")
                .description("哈夫币出售/出租、跑刀代肝、账号租赁、钱包、申诉、后台管理接口")
                .version("1.0.0")
                .build();
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.delta.rent.controller"))
                .paths(PathSelectors.any())
                .build();
    }
}
