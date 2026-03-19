package com.example.hengtai.controller;

/**
 * 认证控制器
 * 处理用户登录认证相关请求，包括用户登录和Token生成
 */
import com.example.hengtai.common.Result;
import com.example.hengtai.dto.LoginRequest;
import com.example.hengtai.dto.LoginResponse;
import com.example.hengtai.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }
}
