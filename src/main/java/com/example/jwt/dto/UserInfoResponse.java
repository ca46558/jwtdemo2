package com.example.jwt.dto;

public class UserInfoResponse {
    private String username;

    public UserInfoResponse(String username) {
        this.username = username;
    }

    public String getUsername() { return username; }
}
