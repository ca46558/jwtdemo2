package com.example.jwt.dao;

import com.example.jwt.entity.User;
import org.springframework.stereotype.Repository;

import java.sql.*;

@Repository
public class UserDao {

    private static final String URL = "jdbc:mysql://localhost:3306/jwt?useSSL=false&serverTimezone=Asia/Taipei";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";



    //註冊
    public boolean register(User user) { //boolean 成功或失敗
        String sql = "INSERT INTO users(username, password, token) VALUES (?, ?, ?)";
        try(Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);//執行完後自動關閉括號內的資源
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername()); //帶第一個參數
            ps.setString(2, user.getPassword()); //第二個
            ps.setString(3, user.getToken()); //第三個
            return ps.executeUpdate() > 0; //至少寫入一行資料回傳true
        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }


    //使用者名稱查詢
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
      try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setString(1, username);
          try(ResultSet rs = ps.executeQuery()){ //執行完後自動關閉ResultSet
              if(rs.next()) return mapRow(rs);//如果有下一筆資料 true 沒有則false,true則轉成物件回傳 大括號
          }
        } catch (SQLException e){
          e.printStackTrace();
      }
      return null;
    }

    //更新token
    public void updateToken(String username, String token) {
        String sql = "UPDATE users SET token = ? WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setString(2, username);
            ps.executeUpdate();//不回傳結果 只更新資料
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    //登出(清除token)
    public void clearToken(String username) {
        String sql = "UPDATE users SET token=NULL WHERE username=?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();//不回傳結果 只更新資料
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //驗token是否存在
    public boolean isTokenValid(String token) {
        String sql = "SELECT COUNT(*) FROM users WHERE token=?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;//如果有下一筆資料 true 沒有則false,如果 >0則代表資料庫中存在token
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private User mapRow(ResultSet rs) throws SQLException {//封裝成User物件,rs內包含id,username,password,token等資料
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setToken(rs.getString("token"));
        return u;
    }
}
