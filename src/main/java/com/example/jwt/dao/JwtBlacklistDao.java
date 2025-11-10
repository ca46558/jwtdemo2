package com.example.jwt.dao;

import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;

@Repository
public class JwtBlacklistDao {

    private static final String URL = "jdbc:mysql://localhost:3306/jwt?useSSL=false&serverTimezone=Asia/Taipei";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    public void  addToBlacklist(String token, String username, LocalDateTime expiredAt) {
        String sql = "INSERT INTO jwt_blacklist (token,username,expired_at) VALUES (?,?,?)";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setString(2, username);
            ps.setTimestamp(3, Timestamp.valueOf(expiredAt));
            ps.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public boolean exist(String token) {
        String sql = "SELECT COUNT(*) FROM jwt_blacklist WHERE token = ?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
