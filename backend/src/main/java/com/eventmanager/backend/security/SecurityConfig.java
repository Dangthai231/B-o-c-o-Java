package com.eventmanager.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * Phân quyền theo vai trò ở backend. Ngoài quy tắc URL dưới đây, các controller còn kiểm tra
 * phạm vi dữ liệu (cán bộ chỉ thao tác sự kiện được phân công, sinh viên chỉ dữ liệu của mình).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String CAN_BO = "CAN_BO";
    private static final String SINH_VIEN = "HOC_SINH";

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login", "/error").permitAll()
                .requestMatchers("/api/admin/**").hasRole(ADMIN)
                .requestMatchers("/api/can-bo/**").hasRole(CAN_BO)
                .requestMatchers("/api/sinh-vien/**").hasRole(SINH_VIEN)
                // Đăng ký: cán bộ / admin xem danh sách và điểm danh; còn lại là thao tác của sinh viên
                .requestMatchers("/api/dang-ky/theo-su-kien", "/api/dang-ky/diem-danh/**").hasAnyRole(ADMIN, CAN_BO)
                .requestMatchers("/api/dang-ky/**").hasRole(SINH_VIEN)

                .requestMatchers("/api/cong-viec/**", "/api/tai-lieu/**", "/api/thongke/**", "/api/nguoi-tham-gia/**")
                    .hasAnyRole(ADMIN, CAN_BO)
                .requestMatchers(HttpMethod.GET, "/api/thong-bao/nhan").authenticated()
                // API thông báo cũ (tạo/sửa/xóa/đăng trực tiếp) chỉ còn cho Admin
                .requestMatchers("/api/thong-bao/**").hasRole(ADMIN)
                .requestMatchers("/api/su-kien/**", "/api/yeu-cau-thay-doi/**", "/api/tai-khoan/**").authenticated()
                .anyRequest().denyAll()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> traLoi(res, 401, "Bạn chưa đăng nhập hoặc phiên đăng nhập đã hết hạn / tài khoản bị khóa"))
                .accessDeniedHandler((req, res, e) -> traLoi(res, 403, "Bạn không có quyền thực hiện chức năng này"))
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static void traLoi(jakarta.servlet.http.HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
