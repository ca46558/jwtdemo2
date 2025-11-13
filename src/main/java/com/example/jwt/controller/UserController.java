package com.example.jwt.controller;

import com.example.jwt.dto.*;
import com.example.jwt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserTokenResponse>> register(@RequestBody UserRegisterRequest req) {
        return ResponseEntity.ok(userService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserTokenResponse>> login(@RequestBody UserLoginRequest req) {
        return ResponseEntity.ok(userService.login(req));
    }

    @GetMapping("/info")
    public ApiResponse<UserInfoResponse> getUserInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        return userService.getUserInfo(username);
    }

    @PostMapping("/logout")
    public ApiResponse<LogoutResponse> logout(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        String authHeader = request.getHeader("Authorization");
        String token = (authHeader != null && authHeader.startsWith("Bearer ")) ? authHeader.substring(7) : null;
        return userService.logout(username, token);
    }
}
