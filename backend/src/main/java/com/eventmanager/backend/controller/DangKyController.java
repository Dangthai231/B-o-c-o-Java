package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.common.TrangThaiSuKien;
import com.eventmanager.backend.entity.DangKySuKien;
import com.eventmanager.backend.entity.SinhVien;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.repository.DangKySuKienRepository;
import com.eventmanager.backend.repository.SinhVienRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Use case "Đăng ký tham gia sự kiện": xem thông tin đăng ký, đăng ký, hủy đăng ký, xem trạng thái.
 * Kèm 2 API cho Cán bộ: xem sinh viên đăng ký theo sự kiện và điểm danh (liên kết Cán bộ - Sinh viên).
 */
@RestController
@RequestMapping("/api/dang-ky")
public class DangKyController {


    @Autowired
    private DangKySuKienRepository repo;

    @Autowired
    private SuKienRepository suKienRepo;

    @Autowired
    private SinhVienRepository sinhVienRepo;

    @Autowired
    private PhamVi phamVi;

    // Cán bộ: sinh viên đã đăng ký (một sự kiện, hoặc tất cả nếu bỏ suKienId), kèm hồ sơ sinh viên.
    // GET /api/dang-ky/theo-su-kien?suKienId=3
    @GetMapping("/theo-su-kien")
    public List<Map<String, Object>> getTheoSuKien(@RequestParam(required = false) Long suKienId, Authentication auth) {
        // Cán bộ chỉ thấy đăng ký của sự kiện mình được phân công; Admin thấy tất cả
        Set<Long> phamViSk = phamVi.phamViSuKien(auth);
        if (suKienId != null) phamVi.kiemTraSuKien(auth, suKienId);
        List<DangKySuKien> ds = (suKienId == null ? repo.findAll() : repo.findBySuKienId(suKienId)).stream()
                .filter(dk -> phamViSk == null || phamViSk.contains(dk.getSuKienId()))
                .toList();
        Map<Long, SuKien> suKien = new HashMap<>();
        List<Map<String, Object>> kq = new ArrayList<>();
        for (DangKySuKien dk : ds) {
            SuKien sk = suKien.computeIfAbsent(dk.getSuKienId(), id -> suKienRepo.findById(id).orElse(null));
            if (sk == null) continue;
            SinhVien sv = sinhVienRepo.findByTenDangNhap(dk.getTenDangNhap()).orElse(null);

            Map<String, Object> row = new HashMap<>();
            row.put("id", dk.getId());
            row.put("suKienId", sk.getId());
            row.put("tenSuKien", sk.getTenSuKien());
            row.put("thoiGianBatDau", sk.getThoiGianBatDau());
            row.put("tenDangNhap", dk.getTenDangNhap());
            row.put("maSinhVien", sv == null ? "" : sv.getMaSinhVien());
            row.put("hoTen", sv == null || sv.getHoTen() == null ? dk.getTenDangNhap() : sv.getHoTen());
            row.put("email", sv == null ? "" : sv.getEmail());
            row.put("soDienThoai", sv == null ? "" : sv.getSoDienThoai());
            row.put("lop", sv == null ? "" : sv.getLop());
            row.put("ngayDangKy", dk.getNgayDangKy());
            row.put("trangThai", dk.getTrangThai());
            kq.add(row);
        }
        // Sắp theo tên sự kiện rồi họ tên; giá trị null xếp cuối (không lỗi NPE)
        Comparator<String> chuoi = Comparator.nullsLast(Comparator.naturalOrder());
        kq.sort(Comparator.comparing((Map<String, Object> m) -> (String) m.get("tenSuKien"), chuoi)
                .thenComparing(m -> (String) m.get("hoTen"), chuoi));
        return kq;
    }

    // Cán bộ điểm danh. PUT /api/dang-ky/diem-danh/5   Body: {"trangThai": "Đã tham gia" | "Vắng mặt" | "Đã đăng ký"}
    // ("Đã đăng ký" = đưa về chưa điểm danh). Sinh viên thấy trạng thái mới ngay ở "Sự kiện của tôi".
    @PutMapping("/diem-danh/{id}")
    public ResponseEntity<?> diemDanh(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        DangKySuKien dk = repo.findById(id).orElse(null);
        if (dk == null) {
            return loi("Không tìm thấy lượt đăng ký");
        }
        phamVi.kiemTraSuKien(auth, dk.getSuKienId());
        SuKien skDd = suKienRepo.findById(dk.getSuKienId()).orElse(null);
        if (skDd != null && HangSo.SK_DA_HUY.equals(skDd.getTrangThai())) {
            return loi("Sự kiện đã hủy, không thể điểm danh");
        }
        String trangThai = body.get("trangThai") == null ? "" : body.get("trangThai").toString();
        if (!Set.of(HangSo.DK_DA_THAM_GIA, HangSo.DK_VANG_MAT, HangSo.DK_DA_DANG_KY).contains(trangThai)) {
            return loi("Trạng thái điểm danh không hợp lệ");
        }
        if (HangSo.DK_DA_HUY.equals(dk.getTrangThai())) {
            return loi("Sinh viên đã hủy đăng ký, không thể điểm danh");
        }
        if (skDd != null && skDd.getThoiGianBatDau() != null && LocalDateTime.now().isBefore(skDd.getThoiGianBatDau())) {
            return loi("Sự kiện chưa bắt đầu, chưa thể điểm danh");
        }
        dk.setTrangThai(trangThai);
        return ResponseEntity.ok(repo.save(dk));
    }

    // Xem thông tin đăng ký: các sự kiện mà sinh viên đã đăng ký (kèm tên, thời gian sự kiện)
    // GET /api/dang-ky/cua-toi?tenDangNhap=hocsinh01
    @GetMapping("/cua-toi")
    public List<Map<String, Object>> getCuaToi(Authentication auth) {
        String tenDangNhap = PhamVi.ten(auth); // không tin tham số client gửi lên
        List<Map<String, Object>> kq = new ArrayList<>();
        for (DangKySuKien dk : repo.findByTenDangNhapOrderByNgayDangKyDesc(tenDangNhap)) {
            SuKien sk = suKienRepo.findById(dk.getSuKienId()).orElse(null);
            if (sk == null) continue;

            Map<String, Object> row = new HashMap<>();
            row.put("id", dk.getId());
            row.put("suKienId", sk.getId());
            row.put("maSuKien", sk.getMaSuKien());
            row.put("tenSuKien", sk.getTenSuKien());
            row.put("diaDiem", sk.getDiaDiem());
            row.put("thoiGianBatDau", sk.getThoiGianBatDau());
            row.put("trangThaiSuKien", TrangThaiSuKien.hienTai(sk));
            row.put("ngayDangKy", dk.getNgayDangKy());
            row.put("trangThai", dk.getTrangThai());
            kq.add(row);
        }
        return kq;
    }

    // Xem trạng thái tham gia của 1 sinh viên với 1 sự kiện
    // GET /api/dang-ky/trang-thai?suKienId=1&tenDangNhap=hocsinh01
    @GetMapping("/trang-thai")
    public Map<String, Object> getTrangThai(@RequestParam Long suKienId, Authentication auth) {
        return repo.findBySuKienIdAndTenDangNhap(suKienId, PhamVi.ten(auth))
                .<Map<String, Object>>map(dk -> Map.of("trangThai", dk.getTrangThai(), "id", dk.getId()))
                .orElse(Map.of("trangThai", "Chưa đăng ký"));
    }

    // Đăng ký tham gia. Body: {"suKienId": 1, "tenDangNhap": "hocsinh01"}
    // Transaction + khóa dòng sự kiện: hai sinh viên đăng ký chỗ cuối cùng cùng lúc thì chỉ một người được nhận.
    @PostMapping("/dang-ky")
    @Transactional
    public ResponseEntity<?> dangKy(@RequestBody Map<String, Object> body, Authentication auth) {
        Long suKienId = docId(body.get("suKienId"));
        if (suKienId == null) {
            return loi("Thiếu hoặc sai suKienId");
        }
        String tenDangNhap = PhamVi.ten(auth);

        SuKien sk = suKienRepo.khoaTheoId(suKienId).orElse(null);
        if (sk == null || !TrangThaiSuKien.daDuyet(sk)) {
            return loi("Sự kiện không tồn tại");
        }
        String ttHienTai = TrangThaiSuKien.hienTai(sk);
        if (HangSo.SK_DA_HUY.equals(ttHienTai) || HangSo.SK_DA_KET_THUC.equals(ttHienTai)) {
            return loi("Sự kiện " + ttHienTai.toLowerCase() + ", không thể đăng ký");
        }
        if (sk.getThoiGianBatDau() != null && sk.getThoiGianBatDau().isBefore(LocalDateTime.now())) {
            return loi("Sự kiện đã bắt đầu, không thể đăng ký");
        }

        DangKySuKien dk = repo.findBySuKienIdAndTenDangNhap(suKienId, tenDangNhap).orElse(null);
        if (dk != null && !HangSo.DK_DA_HUY.equals(dk.getTrangThai())) {
            return loi("Bạn đã đăng ký sự kiện này rồi");
        }

        long soDaDangKy = repo.countBySuKienIdAndTrangThaiNot(suKienId, HangSo.DK_DA_HUY);
        if (sk.getSoLuongToiDa() != null && soDaDangKy >= sk.getSoLuongToiDa()) {
            return loi("Sự kiện đã đủ số lượng người tham gia");
        }

        // Hủy rồi đăng ký lại thì dùng lại dòng cũ
        if (dk == null) {
            dk = new DangKySuKien();
            dk.setSuKienId(suKienId);
            dk.setTenDangNhap(tenDangNhap);
        }
        dk.setNgayDangKy(LocalDateTime.now());
        dk.setTrangThai(HangSo.DK_DA_DANG_KY);
        return ResponseEntity.ok(repo.save(dk));
    }

    // Hủy đăng ký. PUT /api/dang-ky/huy/5?tenDangNhap=hocsinh01
    @PutMapping("/huy/{id}")
    public ResponseEntity<?> huyDangKy(@PathVariable Long id, Authentication auth) {
        String tenDangNhap = PhamVi.ten(auth);
        DangKySuKien dk = repo.findById(id).orElse(null);
        if (dk == null || !dk.getTenDangNhap().equals(tenDangNhap)) {
            return loi("Không tìm thấy đăng ký của bạn");
        }
        if (!HangSo.DK_DA_DANG_KY.equals(dk.getTrangThai())) {
            return loi("Chỉ hủy được khi trạng thái là \"" + HangSo.DK_DA_DANG_KY + "\"");
        }
        SuKien sk = suKienRepo.findById(dk.getSuKienId()).orElse(null);
        if (sk != null && sk.getThoiGianBatDau() != null && sk.getThoiGianBatDau().isBefore(LocalDateTime.now())) {
            return loi("Sự kiện đã bắt đầu, không thể hủy đăng ký");
        }

        dk.setTrangThai(HangSo.DK_DA_HUY);
        return ResponseEntity.ok(repo.save(dk));
    }

    static Long docId(Object v) {
        if (v instanceof Number n) return n.longValue();
        try {
            return v == null ? null : Long.parseLong(v.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ResponseEntity<Map<String, String>> loi(String message) {
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}