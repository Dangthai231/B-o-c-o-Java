package com.eventmanager.backend.security;

import com.eventmanager.backend.admin.common.HangSo;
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
 * Phân quyền ở backend: theo vai trò (ROLE_ADMIN, ROLE_CAN_BO, ROLE_HOC_SINH) cộng với mã quyền
 * (bảng quyen / vai_tro_quyen / tai_khoan_quyen, JwtFilter nạp vào mỗi request).
 * Quyền Admin cấp riêng chỉ MỞ THÊM chức năng; quyền mặc định của từng vai trò giữ nguyên như trước.
 * Ngoài quy tắc URL dưới đây, các controller còn kiểm tra phạm vi dữ liệu
 * (cán bộ chỉ thao tác sự kiện được phân công, sinh viên chỉ dữ liệu của mình).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ROLE_" + HangSo.ADMIN;
    private static final String CAN_BO = "ROLE_" + HangSo.CAN_BO;
    private static final String SINH_VIEN = "ROLE_" + HangSo.HOC_SINH;

    // Mã quyền (khớp danh mục quyền trong AdminSeeder)
    private static final String QL_TAI_KHOAN = "QL_TAI_KHOAN";
    private static final String PHAN_QUYEN = "PHAN_QUYEN";
    private static final String QL_SU_KIEN = "QL_SU_KIEN";
    private static final String DUYET_KE_HOACH = "DUYET_KE_HOACH";
    private static final String LAP_KE_HOACH = "LAP_KE_HOACH";
    private static final String DIEM_DANH = "DIEM_DANH";
    private static final String QL_TAI_LIEU = "QL_TAI_LIEU";
    private static final String TAO_THONG_BAO = "TAO_THONG_BAO";
    private static final String DUYET_THONG_BAO = "DUYET_THONG_BAO";
    private static final String XEM_BAO_CAO = "XEM_BAO_CAO";
    private static final String DANG_KY_SU_KIEN = "DANG_KY_SU_KIEN";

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

                // ----- API quản trị: Admin, hoặc tài khoản được cấp quyền tương ứng -----
                // Chỉ XEM danh sách tài khoản: người phân quyền cần chọn tài khoản để cấp quyền
                .requestMatchers(HttpMethod.GET, "/api/admin/tai-khoan", "/api/admin/tai-khoan/*")
                    .hasAnyAuthority(ADMIN, QL_TAI_KHOAN, PHAN_QUYEN)
                // Chỉ XEM danh sách cán bộ: người quản lý sự kiện cần chọn cán bộ để phân công
                .requestMatchers(HttpMethod.GET, "/api/admin/can-bo").hasAnyAuthority(ADMIN, QL_TAI_KHOAN, QL_SU_KIEN)
                .requestMatchers("/api/admin/tai-khoan/**", "/api/admin/can-bo", "/api/admin/yeu-cau/**")
                    .hasAnyAuthority(ADMIN, QL_TAI_KHOAN)
                .requestMatchers("/api/admin/phan-quyen/**").hasAnyAuthority(ADMIN, PHAN_QUYEN)
                // Duyệt kế hoạch: được xem sự kiện / kế hoạch và duyệt / từ chối, KHÔNG được sửa, xóa, phân công
                .requestMatchers(HttpMethod.PUT, "/api/admin/su-kien/*/duyet", "/api/admin/su-kien/*/tu-choi")
                    .hasAnyAuthority(ADMIN, DUYET_KE_HOACH)
                .requestMatchers(HttpMethod.GET, "/api/admin/su-kien", "/api/admin/su-kien/**")
                    .hasAnyAuthority(ADMIN, QL_SU_KIEN, DUYET_KE_HOACH)
                .requestMatchers("/api/admin/su-kien/**").hasAnyAuthority(ADMIN, QL_SU_KIEN)
                // Duyệt thông báo: xem, duyệt / từ chối, đăng, gỡ. Soạn / sửa thông báo của Admin chỉ Admin
                // (người khác soạn qua /api/can-bo/thong-bao và phải chờ duyệt)
                .requestMatchers(HttpMethod.GET, "/api/admin/thong-bao", "/api/admin/thong-bao/**")
                    .hasAnyAuthority(ADMIN, DUYET_THONG_BAO)
                .requestMatchers(HttpMethod.PUT, "/api/admin/thong-bao/*/duyet", "/api/admin/thong-bao/*/tu-choi",
                        "/api/admin/thong-bao/*/dang", "/api/admin/thong-bao/*/go")
                    .hasAnyAuthority(ADMIN, DUYET_THONG_BAO)
                .requestMatchers("/api/admin/thong-bao/**").hasAuthority(ADMIN)
                .requestMatchers("/api/admin/**").hasAuthority(ADMIN)

                // ----- API của Cán bộ -----
                .requestMatchers("/api/can-bo/ke-hoach/**").hasAnyAuthority(CAN_BO, LAP_KE_HOACH)
                .requestMatchers("/api/can-bo/thong-bao/**").hasAnyAuthority(CAN_BO, TAO_THONG_BAO)
                .requestMatchers("/api/can-bo/**").hasAuthority(CAN_BO)
                .requestMatchers("/api/sinh-vien/**").hasAuthority(SINH_VIEN)

                // Đăng ký: cán bộ / admin xem danh sách và điểm danh; còn lại là thao tác của sinh viên
                .requestMatchers("/api/dang-ky/theo-su-kien", "/api/dang-ky/diem-danh/**")
                    .hasAnyAuthority(ADMIN, CAN_BO, DIEM_DANH)
                .requestMatchers("/api/dang-ky/**").hasAnyAuthority(SINH_VIEN, DANG_KY_SU_KIEN)

                .requestMatchers("/api/cong-viec/**").hasAnyAuthority(ADMIN, CAN_BO, LAP_KE_HOACH)
                .requestMatchers("/api/tai-lieu/**").hasAnyAuthority(ADMIN, CAN_BO, QL_TAI_LIEU)
                .requestMatchers("/api/thongke/**").hasAnyAuthority(ADMIN, CAN_BO, XEM_BAO_CAO)
                .requestMatchers(HttpMethod.GET, "/api/thong-bao/nhan").authenticated()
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
