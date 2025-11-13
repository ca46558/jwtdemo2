package com.example.jwt.dto;

public class UserTokenResponse {
    private String username;
    private String token;

    public UserTokenResponse(String username, String token) {
        this.username = username;
        this.token = token;
    }

    public String getUsername() { return username; }
    public String getToken() { return token; }
}
