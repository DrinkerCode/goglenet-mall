package com.shop.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
@MapperScan("com.shop.mall.mapper")
public class GogleNetMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(GogleNetMallApplication.class, args);
    }
}
