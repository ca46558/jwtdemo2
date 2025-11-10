package com.example.jwt.filter;

import com.example.jwt.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter implements Filter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String authHeader = httpRequest.getHeader("Authorization");
        System.out.println("進入 JwtFilter，Header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("無 Token，放行");
            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        System.out.println("抽出 Token: " + token);

        try {
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                System.out.println("Token 驗證成功，用戶：" + username);

                // 🔹 建立 Authentication 物件（讓 Spring Security 認可）
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username, null, Collections.emptyList());

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(httpRequest));

                // 🔹 放入 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                // 🔹 同時放在 request 屬性，方便 Controller 直接取用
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
