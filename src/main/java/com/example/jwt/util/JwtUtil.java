package com.example.jwt.util;

import com.example.jwt.dao.JwtBlacklistDao;
import com.example.jwt.dao.UserDao;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Key SECRET_KEY = Keys.hmacShaKeyFor(
            "mySuperStrongSecretKeyForJWT1234567890!".getBytes()
    );
    private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 小時

    private final JwtBlacklistDao jwtBlacklistDao;

    public JwtUtil(JwtBlacklistDao jwtBlacklistDao) {
        this.jwtBlacklistDao = jwtBlacklistDao;
    }



    public String generateToken(String username) { //簽發token
        return Jwts.builder()
                .setSubject(username) //把使用者名稱放進 Token 的 payload
                .setIssuedAt(new Date()) //設定 Token 的簽發時間
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) //設定 Token 的過期時間
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256) //SHA256 演算法簽章這一步會讓 Token 無法被竄改
                .compact(); //把所有資訊組合壓縮成一串字串
    }

    public String extractUsername(String token) { //解析 Token → 拿出裡面的 payload → 取出 username
        return Jwts.parserBuilder() //建立一個解析器
                .setSigningKey(SECRET_KEY) //告訴解析器：用同一把密鑰解密、驗證簽章
                .build()
                .parseClaimsJws(token) //解析 Token 並驗證簽章是否正確
                .getBody() //拿出 Token 中的「payload」部分
                .getSubject(); //取出 "sub" 的值，也就是 username
    }


    public Date extractExpiration(String token) { //解析 Token 的過期時間
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }

    public boolean validateToken(String token) { //驗證token是否有效
        try {
            // 先檢查是否在黑名單裡
            if (jwtBlacklistDao.exist(token)) {
                System.out.println("Token 已失效（在黑名單中）");
                return false;
            }

            // 驗證簽章與格式
            Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token);

            // 檢查是否過期
            Date exp = extractExpiration(token);
            if (exp.before(new Date())) {
                System.out.println("Token 已過期");
                return false;
            }

            System.out.println("Token 驗證成功");
            return true;
        } catch (ExpiredJwtException e) {
            System.out.println("Token 已過期");
            return false;
        } catch (JwtException e) {
            System.out.println("Token 驗證失敗：" + e.getMessage());
            return false;
        }
    }
}
