package com.example.hengtai;

/**
 * 恒泰工业物联网平台 - 应用程序入口
 * 负责启动Spring Boot应用，加载配置并初始化所有组件
 */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class HengTaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HengTaiApplication.class, args);
    }

}
