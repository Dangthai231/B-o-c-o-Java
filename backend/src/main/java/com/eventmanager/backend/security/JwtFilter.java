package com.eventmanager.backend.security;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.entity.TaiKhoan;
import com.eventmanager.backend.repository.TaiKhoanQuyenRepository;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import com.eventmanager.backend.repository.VaiTroQuyenRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Đọc "Authorization: Bearer <token>". Vai trò, trạng thái khóa và quyền được đọc lại từ CSDL ở mỗi request,
 * nên khóa tài khoản / đổi vai trò / cấp quyền có hiệu lực ngay, không chờ token hết hạn.
 * Danh sách quyền của người dùng = "ROLE_<vai trò>" + quyền mặc định của vai trò + quyền Admin cấp riêng.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TaiKhoanRepository taiKhoanRepo;
    private final VaiTroQuyenRepository vaiTroQuyenRepo;
    private final TaiKhoanQuyenRepository taiKhoanQuyenRepo;

    public JwtFilter(JwtService jwtService, TaiKhoanRepository taiKhoanRepo,
                     VaiTroQuyenRepository vaiTroQuyenRepo, TaiKhoanQuyenRepository taiKhoanQuyenRepo) {
        this.jwtService = jwtService;
        this.taiKhoanRepo = taiKhoanRepo;
        this.vaiTroQuyenRepo = vaiTroQuyenRepo;
        this.taiKhoanQuyenRepo = taiKhoanQuyenRepo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Claims claims = jwtService.docToken(header.substring(7).trim());
            if (claims != null) {
                taiKhoanRepo.findByTenDangNhap(claims.getSubject())
                        .filter(tk -> !HangSo.TK_BI_KHOA.equals(tk.getTrangThai()))
                        .ifPresent(tk -> SecurityContextHolder.getContext().setAuthentication(
                                new UsernamePasswordAuthenticationToken(tk.getTenDangNhap(), null, dsQuyen(tk))));
            }
        }
        chain.doFilter(request, response);
    }

    private List<GrantedAuthority> dsQuyen(TaiKhoan tk) {
        Set<String> ma = new LinkedHashSet<>();
        ma.add("ROLE_" + tk.getVaiTro());
        vaiTroQuyenRepo.findByVaiTro(tk.getVaiTro()).forEach(v -> ma.add(v.getMaQuyen()));
        // Quyền cấp riêng chỉ có hiệu lực nếu áp dụng được cho vai trò hiện tại (dữ liệu cũ cấp sai thì bỏ qua)
        List<String> capDuoc = HangSo.quyenCapRiengDuoc(tk.getVaiTro());
        taiKhoanQuyenRepo.findByTaiKhoanId(tk.getId()).stream()
                .filter(t -> capDuoc.contains(t.getMaQuyen())).forEach(t -> ma.add(t.getMaQuyen()));
        return ma.stream().<GrantedAuthority>map(SimpleGrantedAuthority::new).toList();
    }
}
