package com.example.hengtai.controller;

/**
 * 页面路由控制器
 * 处理页面跳转请求，将根路径重定向到登录页面
 */
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "redirect:/login.html";
    }
}
