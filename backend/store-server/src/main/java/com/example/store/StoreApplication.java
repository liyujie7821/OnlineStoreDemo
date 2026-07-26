package com.example.store;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 线上商城单体应用启动类。
 * <p>
 * 聚合账户、库存、订单、结算四个限界上下文，单进程 + H2 本地运行。
 * </p>
 */
@SpringBootApplication(scanBasePackages = "com.example")
@MapperScan("com.example.**.infrastructure.mapper")
@EnableScheduling
public class StoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(StoreApplication.class, args);
    }
}
