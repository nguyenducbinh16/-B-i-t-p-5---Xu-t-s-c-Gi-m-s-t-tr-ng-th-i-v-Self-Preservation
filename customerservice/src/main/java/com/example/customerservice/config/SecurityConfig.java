package com.example.customerservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 📌 Security Configuration
 * Cấu hình mã hóa mật khẩu
 */
@Configuration
public class SecurityConfig {

    /**
     * ⭐ BCrypt Password Encoder
     * Mã hóa mật khẩu trước khi lưu vào database
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}