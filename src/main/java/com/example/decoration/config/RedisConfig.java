package com.example.decoration.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    // Redis暂未启用，后续接入时在此配置RedisTemplate
    // 启用步骤：
    // 1. 移除DecorationApplication上的exclude = {RedisAutoConfiguration.class}
    // 2. 在application.yml中配置spring.data.redis连接信息
    // 3. 在此类中配置RedisTemplate Bean
}
