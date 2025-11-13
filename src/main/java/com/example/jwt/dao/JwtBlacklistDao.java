package com.example.jwt.dao;

import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;

@Repository
public class JwtBlacklistDao {

    private static final String URL = "jdbc:mysql://localhost:3306/jwt?useSSL=false&serverTimezone=Asia/Taipei";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    //新增黑名單紀錄
    public void  addToBlacklist(String token, String username, LocalDateTime expiredAt) {
        String sql = "INSERT INTO jwt_blacklist (token,username,expired_at) VALUES (?,?,?)";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setString(2, username);
            ps.setTimestamp(3, Timestamp.valueOf(expiredAt));//LocalDateTime必須轉換成SQL的Timestamp
            ps.executeUpdate(); //執行INSERT
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    //檢查token是否在黑名單
    public boolean exist(String token) {
        String sql = "SELECT COUNT(*) FROM jwt_blacklist WHERE token = ?"; //COUNT(*) 會回傳筆數，如果結果大於 0，代表該 Token 存在。
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token); //把查詢條件帶入 SQL。 EX："SELECT COUNT(*) FROM jwt_blacklist WHERE token = 'abc123'"
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0; //取得第一欄（COUNT(*) 的數字）。大於0則代表token存在黑名單中回傳true，否則回傳false
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
