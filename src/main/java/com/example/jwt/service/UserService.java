package com.example.jwt.service;

import com.example.jwt.dao.JwtBlacklistDao;
import com.example.jwt.dao.UserDao;
import com.example.jwt.dto.*;
import com.example.jwt.entity.User;
import com.example.jwt.util.JwtUtil;
import com.example.jwt.util.PasswordUtil;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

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

    public ApiResponse<UserTokenResponse> register(UserRegisterRequest req) {
        if (userDao.findByUsername(req.getUsername()) != null)
            return ApiResponse.error("BAD_REQUEST", "帳號已存在");

        String hashed = PasswordUtil.hash(req.getPassword());
        String token = jwtUtil.generateToken(req.getUsername());
        User user = new User(req.getUsername(), hashed, token);

        boolean success = userDao.register(user);
        if (!success) return ApiResponse.error("INTERNAL_ERROR", "註冊失敗");
        return ApiResponse.success(new UserTokenResponse(req.getUsername(), token), "註冊成功");
    }

    public ApiResponse<UserTokenResponse> login(UserLoginRequest req) {
        User user = userDao.findByUsername(req.getUsername());
        if (user == null) return ApiResponse.error("BAD_REQUEST", "帳號不存在");

        String hashed = PasswordUtil.hash(req.getPassword());
        if (!hashed.equals(user.getPassword())) return ApiResponse.error("UNAUTHORIZED", "密碼錯誤");

        String token = jwtUtil.generateToken(req.getUsername());
        userDao.updateToken(req.getUsername(), token);
        return ApiResponse.success(new UserTokenResponse(req.getUsername(), token), "登入成功");
    }

    public ApiResponse<UserInfoResponse> getUserInfo(String username) {
        if (username == null) return ApiResponse.error("UNAUTHORIZED", "未登入");
        return ApiResponse.success(new UserInfoResponse(username), "查詢成功");
    }

    public ApiResponse<LogoutResponse> logout(String username, String token) {
        if (token == null || token.isEmpty()) return ApiResponse.error("BAD_REQUEST", "無效的 Token");

        Date exp = jwtUtil.extractExpiration(token);
        LocalDateTime expiredAt = exp.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        jwtBlacklistDao.addToBlacklist(token, username, expiredAt);
        userDao.clearToken(username);

        return ApiResponse.success(new LogoutResponse(username, "登出成功"), "登出成功");
    }
}
