package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.service.ThongBaoAdminService;
import com.eventmanager.backend.entity.SinhVien;
import com.eventmanager.backend.repository.SinhVienRepository;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Use case "Quản lý thông tin cá nhân": xem thông tin, cập nhật ngày sinh.
 * Họ tên / email / SĐT / lớp phải gửi "Yêu cầu thay đổi thông tin" (POST /api/yeu-cau-thay-doi/gui) để Admin duyệt.
 * Kèm thông báo dành cho sinh viên (liên kết với phần Admin duyệt thông báo).
 */
@RestController
@RequestMapping("/api/sinh-vien")
public class SinhVienController {

    @Autowired
    private SinhVienRepository repo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private ThongBaoAdminService thongBaoService;

    // Thông báo sinh viên được xem: Admin đã đăng, gửi cho "Tất cả người tham gia" hoặc "Sinh viên".
    @GetMapping("/thong-bao")
    public List<Map<String, Object>> getThongBao(Authentication auth) {
        return thongBaoService.nhanDuoc(HangSo.HOC_SINH, PhamVi.ten(auth));
    }

    // GET /api/sinh-vien/thong-tin  (người dùng lấy từ token)
    @GetMapping("/thong-tin")
    public ResponseEntity<?> getThongTin(Authentication auth) {
        String tenDangNhap = PhamVi.ten(auth);
        if (taiKhoanRepo.findByTenDangNhap(tenDangNhap).isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Tài khoản không tồn tại"));
        }
        // Tài khoản chưa có hồ sơ thì tạo hồ sơ trống
        SinhVien sv = repo.findByTenDangNhap(tenDangNhap).orElseGet(() -> {
            SinhVien moi = new SinhVien();
            moi.setTenDangNhap(tenDangNhap);
            return repo.save(moi);
        });
        return ResponseEntity.ok(sv);
    }

    // PUT /api/sinh-vien/cap-nhat   Body: {"ngaySinh": "2004-05-20"}
    // Chỉ ngày sinh được sửa trực tiếp; các trường khác đi qua yêu cầu thay đổi để Admin duyệt.
    @PutMapping("/cap-nhat")
    public ResponseEntity<?> capNhat(Authentication auth, @RequestBody SinhVien moi) {
        SinhVien sv = repo.findByTenDangNhap(PhamVi.ten(auth)).orElse(null);
        if (sv == null) {
            return ResponseEntity.status(404).body(Map.of("message", "Không tìm thấy hồ sơ sinh viên"));
        }
        sv.setNgaySinh(moi.getNgaySinh());
        return ResponseEntity.ok(repo.save(sv));
    }
}
