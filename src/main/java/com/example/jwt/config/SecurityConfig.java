package com.example.jwt.config;

import com.example.jwt.filter.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 關掉 CSRF (前後端分離一定要關)
                .csrf(csrf -> csrf.disable())

                // 關掉 Spring Security 預設登入表單
                .formLogin(login -> login.disable())

                // 授權規則
                .authorizeHttpRequests(auth -> auth
                        // 允許靜態資源（像 html, js, css）
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/jwt.html",
                                "/css/**",
                                "/js/**",
                                "/img/**",
                                "/images/**",
                                "/static/**"
                        ).permitAll()

                        // 允許註冊與登入 API
                        .requestMatchers("/api/user/register", "/api/user/login").permitAll()

                        // 其他全部要驗證
                        .anyRequest().authenticated()
                )

                // 自訂的 JWT Filter 插進去
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
                // 自訂的 JwtFilter 插在 Spring Security 的「使用者密碼登入 Filter」之前執行

        return http.build();
    }
}
