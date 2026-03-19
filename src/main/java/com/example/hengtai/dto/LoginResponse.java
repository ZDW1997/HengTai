package com.example.hengtai.dto;

import lombok.Data;

/**
 * 用户登录响应DTO
 * 用于返回登录成功后的Token和用户信息
 */
@Data
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String nickname;
}
