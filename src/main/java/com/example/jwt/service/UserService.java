package com.example.jwt.service;

import com.example.jwt.dao.JwtBlacklistDao;
import com.example.jwt.dao.UserDao;
import com.example.jwt.entity.User;
import com.example.jwt.util.JwtUtil;
import com.example.jwt.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final UserDao userDao;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistDao jwtBlacklistDao;

    public UserService(UserDao userDao, JwtUtil jwtUtil, JwtBlacklistDao jwtBlacklistDao) {
        this.userDao = userDao;
        this.jwtUtil = jwtUtil;
        this.jwtBlacklistDao = jwtBlacklistDao;
    }

    // 註冊邏輯
    public Map<String, Object> register(String username, String password) {
        Map<String, Object> res = new HashMap<>();

        if (userDao.findByUsername(username) != null) {
            res.put("message", "帳號已存在");
            return res;
        }

        String hashed = PasswordUtil.hash(password);
        String token = jwtUtil.generateToken(username);

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashed);
        user.setToken(token);

        boolean success = userDao.register(user);
        res.put("message", success ? "註冊成功" : "註冊失敗");
        res.put("token", token);
        return res;
    }

    // 登入邏輯
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> res = new HashMap<>();

        User user = userDao.findByUsername(username);
        if (user == null) {
            res.put("message", "帳號不存在");
            return res;
        }

        String hashed = PasswordUtil.hash(password);
        if (!hashed.equals(user.getPassword())) {
            res.put("message", "密碼錯誤");
            return res;
        }

        String token = jwtUtil.generateToken(username);
        userDao.updateToken(username, token);

        res.put("message", "登入成功");
        res.put("token", token);
        return res;
    }

    // 查詢使用者資訊
    public Map<String, Object> getUserInfo(String username) {
        Map<String, Object> res = new HashMap<>();
        if (username == null) {
            res.put("message", "未登入或 Token 無效");
            return res;
        }
        res.put("username", username);
        return res;
    }

    // 登出邏輯
    public Map<String, Object> logout(String username, String token) {
        Map<String, Object> res = new HashMap<>();

        if (token == null || token.isEmpty()) {
            res.put("message", "無效的 Token");
            return res;
        }

        Date exp = jwtUtil.extractExpiration(token);
        LocalDateTime expiredAt = exp.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        jwtBlacklistDao.addToBlacklist(token, username, expiredAt);
        userDao.clearToken(username);

        res.put("message", "登出成功");
        return res;
    }
}
