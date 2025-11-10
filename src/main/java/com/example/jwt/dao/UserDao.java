package com.example.jwt.dao;

import com.example.jwt.entity.User;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;
import org.springframework.stereotype.Repository;

import java.sql.*;

@Repository
public class UserDao {

    private static final String URL = "jdbc:mysql://localhost:3306/jwt?useSSL=false&serverTimezone=Asia/Taipei";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";



    public boolean register(User user) {
        String sql = "INSERT INTO users(username, password, token) VALUES (?, ?, ?)";
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getToken());
            return ps.executeUpdate() > 0;
        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }


    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
      try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setString(1, username);
          try(ResultSet rs = ps.executeQuery()){
              if(rs.next()) return mapRow(rs);
          }
        } catch (SQLException e){
          e.printStackTrace();
      }
      return null;
    }

    public void updateToken(String username, String token) {
        String sql = "UPDATE users SET token = ? WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void clearToken(String username) {
        String sql = "UPDATE users SET token=NULL WHERE username=?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isTokenValid(String token) {
        String sql = "SELECT COUNT(*) FROM users WHERE token=?";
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

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setToken(rs.getString("token"));
        return u;
    }
}
