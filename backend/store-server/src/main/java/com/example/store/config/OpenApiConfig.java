package com.example.store.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger 文档配置。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("线上商城 Demo API")
                        .description("""
                                模块化单体商城后端接口文档。
                                涵盖账户（充值/钱包）、商品库存、订单（先下单后付款）、日结算等能力。
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("OnlineStoreDemo")));
    }
}
