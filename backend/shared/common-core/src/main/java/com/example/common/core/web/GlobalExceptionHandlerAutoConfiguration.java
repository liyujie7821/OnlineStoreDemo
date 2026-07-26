package com.example.common.core.web;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 全局异常处理器自动配置类。
 * <p>
 * 在 Spring Web 环境下自动注册 {@link GlobalExceptionHandler} Bean，
 * 若应用已自定义同名 Bean 则跳过注册，避免覆盖用户配置。
 * </p>
 */
@Configuration
@ConditionalOnClass(name = "org.springframework.web.bind.annotation.RestControllerAdvice")
public class GlobalExceptionHandlerAutoConfiguration {

    /**
     * 注册默认的全局异常处理器 Bean。
     *
     * @return {@link GlobalExceptionHandler} 实例
     */
    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
