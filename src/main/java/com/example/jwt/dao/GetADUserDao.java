package com.example.jwt.dao;

import com.example.jwt.entity.GetADUserEntity;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Repository
public class GetADUserDao {

    private static final String URL = "jdbc:mysql://localhost:3306/jwt-demo?useSSL=false&serverTimezone=Asia/Taipei";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    public void save(GetADUserEntity user) {

        String sql = "INSERT INTO ldap_users (user_name, user_account, mail, phone, search_base) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);//執行完後自動關閉括號內的資源
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getUserAccount());
            ps.setString(3, user.getMail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getSearchBase());

            ps.executeUpdate(); //執行insert指令


        } catch (SQLException e){
            e.printStackTrace();
            throw new RuntimeException("Failed to insert AD user");
        }
    }
}
