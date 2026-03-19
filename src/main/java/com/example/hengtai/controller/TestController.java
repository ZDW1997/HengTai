package com.example.hengtai.controller;

/**
 * 测试控制器
 * 提供测试接口，用于验证Token有效性和获取当前用户信息
 */
import com.example.hengtai.common.Result;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/user/info")
    public Result<Map<String, Object>> getUserInfo(Authentication authentication) {
        Map<String, Object> data = new HashMap<>();
        data.put("username", authentication.getName());
        data.put("userId", authentication.getCredentials());
        data.put("message", "Token验证成功");
        return Result.success(data);
    }
}
