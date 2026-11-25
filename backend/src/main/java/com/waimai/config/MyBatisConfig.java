package com.waimai.config;

import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置类
 * 主要配置已在 application.yml 中完成
 * 包括：驼峰命名映射、Mapper XML 路径、类型别名包等
 * 此类预留用于后续自定义 MyBatis 配置（如自定义类型处理器等）
 */
@Configuration
public class MyBatisConfig {
    // 当前 MyBatis 配置通过 application.yml 完成
    // 如需自定义插件或类型处理器，可在此类中添加 @Bean 方法
}
