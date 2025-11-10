package com.example.jwt.controller;

import com.example.jwt.dao.JwtBlacklistDao;
import com.example.jwt.dao.UserDao;
import com.example.jwt.entity.User;
import com.example.jwt.util.JwtUtil;
import com.example.jwt.util.PasswordUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserDao userDao;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private JwtBlacklistDao jwtBlacklistDao;

    @PostMapping("/register")
    public String register(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");

        if (userDao.findByUsername(username) != null)
            return "帳號已存在";

        String hashed = PasswordUtil.hash(password);
        String token = jwtUtil.generateToken(username);

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashed);
        user.setToken(token);

        return userDao.register(user)
                ? "註冊成功，token: " + token
                : "註冊失敗";
    }

    @PostMapping("/login")
    public String login(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");

        User user = userDao.findByUsername(username);
        if (user == null) return "帳號不存在";

        String hashed = PasswordUtil.hash(password);
        if (!hashed.equals(user.getPassword()))
            return "密碼錯誤";

        String token = jwtUtil.generateToken(username);
        userDao.updateToken(username, token);
        return "登入成功，token: " + token;
    }

    @GetMapping("/info")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");

        Map<String, Object> map = new HashMap<>();
        map.put("username", username);
        return map;
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        String token = request.getHeader("Authorization").substring(7);

        Date exp = jwtUtil.extractExpiration(token);
        LocalDateTime expiredAt = exp.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        jwtBlacklistDao.addToBlacklist(token, username, expiredAt);
        userDao.clearToken(username);

        return "登出成功";
    }

}
