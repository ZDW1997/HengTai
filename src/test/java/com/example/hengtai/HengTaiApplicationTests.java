package com.example.hengtai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
class HengTaiApplicationTests {

    @Test
    void contextLoads() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // 验证密码
        boolean matches = passwordEncoder.matches("123456",
                "$2a$10$asoehvhFt/M9NnGfGR6ZFuErLK.QZCN7B08VWvVh9OVFYlQ9vygkS");

        System.out.println("密码匹配: " + matches); // 应该输出 true
    }

    public static void main(String[] args) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // 验证密码
        boolean matches = passwordEncoder.matches("123456",
                "$2a$10$asoehvhFt/M9NnGfGR6ZFuErLK.QZCN7B08VWvVh9OVFYlQ9vygkS");

        System.out.println("密码匹配: " + matches); // 应该输出 true
    }
}
