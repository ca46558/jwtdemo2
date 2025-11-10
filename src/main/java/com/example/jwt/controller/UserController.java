package com.example.jwt.controller;

import com.example.jwt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 註冊
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        return userService.register(username, password);
    }

    // 登入
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        return userService.login(username, password);
    }

    // 查詢使用者資訊
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        return userService.getUserInfo(username);
    }

    // 登出
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        String token = request.getHeader("Authorization") != null
                ? request.getHeader("Authorization").substring(7)
                : null;
        return userService.logout(username, token);
    }
}
