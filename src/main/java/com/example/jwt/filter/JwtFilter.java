package com.example.jwt.filter;

import com.example.jwt.dao.UserDao;
import com.example.jwt.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter implements Filter {//實作Filter,在所有請求進入系統之前（到達 Controller 之前)先讓我檢查一遍要不要放行

    private final JwtUtil jwtUtil;
    private final UserDao userDao;

    public JwtFilter(JwtUtil jwtUtil, UserDao userDao) {
        this.jwtUtil = jwtUtil;
        this.userDao = userDao;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {//FilterChain 代表「過濾鏈」，執行完本過濾器後，會繼續執行下一個過濾器或 Controller,這裡是進行 JWT 驗證 的地方

        HttpServletRequest httpRequest = (HttpServletRequest) request;//須轉型成HTTP才能使用.getHeader()、.setStatus等方法
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String authHeader = httpRequest.getHeader("Authorization");//從 HTTP 請求頭中取得 Authorization 欄位
        System.out.println("進入 JwtFilter，Header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {//檢查請求裡有沒有帶token如果沒有就直接放行不要驗證 EX:註冊、登入
            System.out.println("無 Token，放行");
            chain.doFilter(request, response);//把請求交給下一個 Filter 或 Controller 繼續執行
            return;
        }

        String token = authHeader.substring(7);//跳過前 7 個字元（"Bearer "）只留下真正的token
        System.out.println("抽出 Token: " + token);

        try {
            if (jwtUtil.validateToken(token)) {//驗證token是否有效
                if (!userDao.isTokenValid(token)) {
                    System.out.println("Token 不存在於資料庫，拒絕訪問");
                    httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return;
                };//解析使用者身分

                String username = jwtUtil.extractUsername(token);
                System.out.println("Token 驗證成功，用戶：" + username);

                // 建立 Authentication 物件（讓 Spring Security 認可）
                UsernamePasswordAuthenticationToken authentication =//代表一個已經被驗證過（或正在驗證中）的使用者身分資訊
                        new UsernamePasswordAuthenticationToken(
                                username, null, Collections.emptyList());// username型別:object登入者的身分（這裡是從 JWT 拿到的使用者名稱),null型別:object密碼（登入後就不需要保留）,權限清單

                authentication.setDetails(//把這次 HTTP 請求的「附加資訊」（例如 IP、Session ID、瀏覽器資訊）加進 Authentication 物件裡
                        new WebAuthenticationDetailsSource().buildDetails(httpRequest));

                // 放入 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);//告訴 Spring Security：這個 request 的使用者是誰、而且他已經被驗證過了

                // 同時放在 request 屬性，方便 Controller 直接取用
                httpRequest.setAttribute("username", username);

            } else {
                System.out.println("Token 驗證失敗");
            }
        } catch (Exception e) {
            System.out.println("Token 驗證例外: " + e.getMessage());
        }

        chain.doFilter(request, response);
    }
}
