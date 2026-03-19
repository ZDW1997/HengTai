package com.example.hengtai.config;

/**
 * JWT配置属性类
 * 从application.properties加载JWT相关配置，包括密钥和过期时间
 */
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "hengtai-jwt-secret-key-2024-very-long-and-secure-key-for-hmac-sha";
    private long expiration = 30L * 24 * 60 * 60 * 1000; // 30天

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    // 过期时间
    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}
