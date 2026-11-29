package com.delta.rent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 三角洲哈夫币租赁 / 担保交易平台启动类。
 *
 * <p>说明：
 * 1. @SpringBootApplication 开启自动配置、组件扫描；
 * 2. @MapperScan 扫描 MyBatis Mapper 接口；
 * 3. @EnableScheduling 开启定时任务，用于订单超时自动确认。</p>
 */
@SpringBootApplication
@MapperScan("com.delta.rent.mapper")
@EnableScheduling
public class DeltaRentApplication {

    /**
     * 应用入口方法。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(DeltaRentApplication.class, args);
    }
}
