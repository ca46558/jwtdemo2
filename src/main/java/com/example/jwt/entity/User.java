package com.example.jwt.entity;

public class User {
    private int id;
    private String username;
    private String password;
    private String token;

    // ✅ 無參數建構子（系統需要）
    public User() {}

    // ✅ 三個參數的建構子（這是你註冊時會用到的）
    public User(String username, String password, String token) {
        this.username = username;
        this.password = password;
        this.token = token;
    }

    // Getter / Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
