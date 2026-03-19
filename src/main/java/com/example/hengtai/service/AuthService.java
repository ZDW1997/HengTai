package com.example.hengtai.service;

/**
 * 认证服务类
 * 处理用户登录逻辑，包括密码验证和Token生成
 */
import com.example.hengtai.dto.LoginRequest;
import com.example.hengtai.dto.LoginResponse;
import com.example.hengtai.entity.User;
import com.example.hengtai.mapper.UserMapper;
import com.example.hengtai.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        boolean matches = passwordEncoder.matches("123456",
                "$2a$10$asoehvhFt/M9NnGfGR6ZFuErLK.QZCN7B08VWvVh9OVFYlQ9vygkS");
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getId());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());

        return response;
    }
}
