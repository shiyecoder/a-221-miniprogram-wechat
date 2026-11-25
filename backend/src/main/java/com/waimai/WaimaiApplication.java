package com.waimai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 外卖点餐系统启动类
 * 基于微信小程序的外卖点餐系统后端服务
 */
@SpringBootApplication
@MapperScan("com.waimai.mapper")
public class WaimaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WaimaiApplication.class, args);
    }
}
