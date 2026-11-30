package com.eventmanager.backend.security;

import com.eventmanager.backend.repository.TaiKhoanRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Đọc "Authorization: Bearer <token>". Vai trò và trạng thái khóa được đọc lại từ CSDL ở mỗi request,
 * nên khóa tài khoản / đổi vai trò có hiệu lực ngay, không chờ token hết hạn.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TaiKhoanRepository taiKhoanRepo;

    public JwtFilter(JwtService jwtService, TaiKhoanRepository taiKhoanRepo) {
        this.jwtService = jwtService;
        this.taiKhoanRepo = taiKhoanRepo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Claims claims = jwtService.docToken(header.substring(7).trim());
            if (claims != null) {
                taiKhoanRepo.findByTenDangNhap(claims.getSubject())
                        .filter(tk -> !"BI_KHOA".equals(tk.getTrangThai()))
                        .ifPresent(tk -> SecurityContextHolder.getContext().setAuthentication(
                                new UsernamePasswordAuthenticationToken(tk.getTenDangNhap(), null,
                                        List.of(new SimpleGrantedAuthority("ROLE_" + tk.getVaiTro())))));
            }
        }
        chain.doFilter(request, response);
    }
}
