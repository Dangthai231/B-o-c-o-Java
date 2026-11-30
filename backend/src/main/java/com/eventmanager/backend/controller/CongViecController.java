package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.TrangThaiSuKien;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.common.LoiNghiepVu;
import com.eventmanager.backend.entity.CongViec;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.entity.TaiKhoan;
import com.eventmanager.backend.repository.CongViecRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Quản lý công việc (dùng chung Admin và Cán bộ).
 * - Admin: giao / sửa / thu hồi mọi công việc, theo dõi tiến độ toàn hệ thống.
 * - Cán bộ: chỉ thấy công việc của sự kiện mình được phân công hoặc công việc giao cho mình;
 *   cập nhật tiến độ / trạng thái các việc đó; chỉ sửa toàn bộ / xóa việc do chính mình giao.
 */
@RestController
@RequestMapping("/api/cong-viec")
public class CongViecController {

    static final List<String> DS_TRANG_THAI = List.of("Chưa bắt đầu", "Đang thực hiện", "Hoàn thành", "Tạm hoãn");

    @Autowired
    private CongViecRepository repo;

    @Autowired
    private SuKienRepository suKienRepo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private PhamVi phamVi;

    /** Việc thuộc phạm vi cán bộ: sự kiện được phân công, hoặc việc giao đích danh cho cán bộ. */
    public static boolean trongPhamVi(CongViec cv, String ten, Set<Long> suKienDuocGiao) {
        return (cv.getSuKienId() != null && suKienDuocGiao.contains(cv.getSuKienId()))
                || ten.equalsIgnoreCase(cv.getTenDangNhapNhanSu());
    }

    private List<CongViec> loc(List<CongViec> ds, Authentication auth) {
        if (PhamVi.laAdmin(auth)) return ds;
        String ten = PhamVi.ten(auth);
        Set<Long> ids = phamVi.suKienDuocGiao(ten);
        return ds.stream().filter(cv -> trongPhamVi(cv, ten, ids)).toList();
    }

    // 1. Danh sách công việc, các bộ lọc tùy chọn áp dụng đồng thời (AND), đã giới hạn theo phạm vi người gọi
    @GetMapping("/danh-sach")
    public List<CongViec> getDanhSach(
            @RequestParam(required = false) Long suKienId,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String nhanSu,
            Authentication auth) {
        List<CongViec> ds = suKienId != null ? repo.findBySuKienIdOrderByIdDesc(suKienId) : repo.findAllByOrderByIdDesc();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            String tt = trangThai.trim();
            ds = ds.stream().filter(cv -> tt.equals(cv.getTrangThai())).toList();
        }
        if (nhanSu != null && !nhanSu.isBlank()) {
            String ten = nhanSu.trim();
            ds = ds.stream()
                    .filter(cv -> cv.getNhanSu() != null
                            && (cv.getNhanSu().equalsIgnoreCase(ten) || ten.equalsIgnoreCase(cv.getTenDangNhapNhanSu())))
                    .toList();
        }
        return loc(ds, auth);
    }

    @GetMapping("/theo-su-kien/{suKienId}")
    public List<CongViec> theoSuKien(@PathVariable Long suKienId, Authentication auth) {
        return loc(repo.findBySuKienIdOrderByIdDesc(suKienId), auth);
    }

    @GetMapping("/theo-trang-thai")
    public List<CongViec> theoTrangThai(@RequestParam String trangThai, Authentication auth) {
        return loc(repo.findByTrangThaiOrderByIdDesc(trangThai), auth);
    }

    // 2. Thống kê & tiến độ (theo phạm vi người gọi)
    @GetMapping("/thong-ke")
    public Map<String, Object> thongKe(Authentication auth) {
        List<CongViec> ds = loc(repo.findAll(), auth);
        Map<String, Object> map = new HashMap<>();
        map.put("tongCong", ds.size());
        for (String[] k : new String[][]{{"chuaBatDau", "Chưa bắt đầu"}, {"dangThucHien", "Đang thực hiện"},
                {"hoanThanh", "Hoàn thành"}, {"tamHoan", "Tạm hoãn"}}) {
            map.put(k[0], ds.stream().filter(cv -> k[1].equals(cv.getTrangThai())).count());
        }
        map.put("quaHan", ds.stream().filter(CongViec::isQuaHan).count());
        map.put("tienDoTrungBinh", Math.round(ds.stream()
                .mapToInt(cv -> cv.getTienDo() == null ? 0 : cv.getTienDo()).average().orElse(0)));
        return map;
    }

    // 3. Sự kiện để gắn công việc: Admin = mọi sự kiện đã duyệt; Cán bộ = sự kiện được phân công
    @GetMapping("/su-kien")
    public List<Map<String, Object>> danhSachSuKien(Authentication auth) {
        Set<Long> phamViSk = phamVi.phamViSuKien(auth);
        return suKienRepo.findAll().stream()
                .filter(sk -> TrangThaiSuKien.daDuyet(sk))
                .filter(sk -> phamViSk == null || phamViSk.contains(sk.getId()))
                .map(sk -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", sk.getId());
                    m.put("maSuKien", sk.getMaSuKien());
                    m.put("tenSuKien", sk.getTenSuKien());
                    m.put("trangThai", TrangThaiSuKien.hienTai(sk));
                    return m;
                }).toList();
    }

    // 4. Danh sách cán bộ đang hoạt động để phân công
    @GetMapping("/nhan-su")
    public List<Map<String, Object>> danhSachNhanSu() {
        List<TaiKhoan> canBoList = taiKhoanRepo.findByVaiTroOrderByHoTenAsc("CAN_BO");
        return canBoList.stream().filter(tk -> !HangSo.TK_BI_KHOA.equals(tk.getTrangThai())).map(tk -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", tk.getId());
            m.put("tenDangNhap", tk.getTenDangNhap());
            String hoTen = (tk.getHoTen() != null && !tk.getHoTen().isBlank())
                    ? tk.getHoTen() + " (" + tk.getTenDangNhap() + ")"
                    : tk.getTenDangNhap();
            m.put("hienThi", hoTen);
            return m;
        }).toList();
    }

    // 5. Thêm công việc (giao việc)
    @PostMapping("/them")
    public ResponseEntity<CongViec> themCongViec(@RequestBody CongViec cv, Authentication auth) {
        kiemTraSuKienHopLe(cv.getSuKienId(), auth, !PhamVi.laAdmin(auth));
        kiemTraNoiDung(cv);
        cv.setId(null);
        if (cv.getMaCv() == null || cv.getMaCv().isBlank()) {
            cv.setMaCv(sinhMa());
        }
        dongBoTenSuKien(cv);
        cv.setNguoiGiao(PhamVi.ten(auth)); // người giao = người đang đăng nhập
        if (cv.getTrangThai() == null || cv.getTrangThai().isBlank()) {
            cv.setTrangThai("Chưa bắt đầu");
        }
        if (cv.getTienDo() == null) {
            cv.setTienDo("Hoàn thành".equals(cv.getTrangThai()) ? 100 : 0);
        }
        return ResponseEntity.ok(repo.save(cv));
    }

    // 6. Sửa toàn bộ công việc: Admin, hoặc cán bộ đã giao việc đó (trong phạm vi)
    @PutMapping("/cap-nhat/{id}")
    public ResponseEntity<CongViec> capNhat(@PathVariable Long id, @RequestBody CongViec cvDetails, Authentication auth) {
        CongViec cv = layVaKiemTraQuyenSua(id, auth);
        kiemTraSuKienHopLe(cvDetails.getSuKienId(), auth, !PhamVi.laAdmin(auth));
        kiemTraNoiDung(cvDetails);
        if (cvDetails.getMaCv() != null && !cvDetails.getMaCv().isBlank()) {
            cv.setMaCv(cvDetails.getMaCv());
        }
        cv.setTenCongViec(cvDetails.getTenCongViec());
        cv.setMoTa(cvDetails.getMoTa());
        cv.setTrangThai(cvDetails.getTrangThai() == null ? cv.getTrangThai() : cvDetails.getTrangThai());
        cv.setTienDo(cvDetails.getTienDo() == null ? cv.getTienDo() : cvDetails.getTienDo());
        cv.setNhanSu(cvDetails.getNhanSu());
        cv.setSuKienId(cvDetails.getSuKienId());
        cv.setTenSuKien(cvDetails.getTenSuKien());
        dongBoTenSuKien(cv);
        cv.setMucDoUuTien(cvDetails.getMucDoUuTien());
        cv.setHanChot(cvDetails.getHanChot());
        if ("Hoàn thành".equals(cv.getTrangThai())) {
            cv.setTienDo(100);
        }
        return ResponseEntity.ok(repo.save(cv));
    }

    // 7. Phân công / đổi người thực hiện
    @PutMapping("/phan-cong/{id}")
    public ResponseEntity<CongViec> phanCong(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        CongViec cv = layVaKiemTraQuyenSua(id, auth);
        if (body.get("nhanSu") != null) {
            cv.setNhanSu(body.get("nhanSu").toString().trim());
            kiemTraNguoiThucHien(cv); // cùng điều kiện như khi thêm / sửa công việc
        }
        if (body.get("mucDoUuTien") != null) {
            cv.setMucDoUuTien(body.get("mucDoUuTien").toString().trim());
        }
        if (body.get("moTa") != null) {
            cv.setMoTa(body.get("moTa").toString().trim());
        }
        return ResponseEntity.ok(repo.save(cv));
    }

    // 8. Cập nhật trạng thái & tiến độ: Admin, hoặc cán bộ có công việc trong phạm vi
    @PutMapping("/cap-nhat-trang-thai/{id}")
    public ResponseEntity<CongViec> capNhatTrangThai(@PathVariable Long id,
                                                      @RequestParam String trangThai,
                                                      @RequestParam(required = false) Integer tienDo,
                                                      Authentication auth) {
        CongViec cv = repo.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("công việc"));
        if (!PhamVi.laAdmin(auth)) {
            String ten = PhamVi.ten(auth);
            if (!trongPhamVi(cv, ten, phamVi.suKienDuocGiao(ten))) {
                throw new LoiNghiepVu(403, "Công việc này không thuộc phạm vi bạn được giao");
            }
        }
        if (!DS_TRANG_THAI.contains(trangThai)) throw new LoiNghiepVu("Trạng thái công việc không hợp lệ");
        cv.setTrangThai(trangThai);
        if (tienDo != null) {
            cv.setTienDo(Math.max(0, Math.min(100, tienDo)));
        }
        if ("Hoàn thành".equals(trangThai)) {
            cv.setTienDo(100);
        } else if ("Chưa bắt đầu".equals(trangThai) && tienDo == null) {
            cv.setTienDo(0);
        }
        return ResponseEntity.ok(repo.save(cv));
    }

    // 9. Xóa (thu hồi) công việc
    @DeleteMapping("/xoa/{id}")
    public ResponseEntity<Void> xoa(@PathVariable Long id, Authentication auth) {
        CongViec cv = layVaKiemTraQuyenSua(id, auth);
        repo.delete(cv);
        return ResponseEntity.ok().build();
    }

    // ==================== HÀM PHỤ ====================

    private CongViec layVaKiemTraQuyenSua(Long id, Authentication auth) {
        CongViec cv = repo.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("công việc"));
        if (PhamVi.laAdmin(auth)) return cv;
        String ten = PhamVi.ten(auth);
        boolean coSuKien = cv.getSuKienId() != null && phamVi.suKienDuocGiao(ten).contains(cv.getSuKienId());
        if (!coSuKien || !ten.equals(cv.getNguoiGiao())) {
            throw new LoiNghiepVu(403, "Bạn chỉ được sửa / xóa công việc do mình giao trong sự kiện được phân công. "
                    + "Công việc được giao cho bạn thì dùng chức năng cập nhật trạng thái / tiến độ.");
        }
        return cv;
    }

    private void kiemTraSuKienHopLe(Long suKienId, Authentication auth, boolean batBuoc) {
        if (suKienId == null) {
            if (batBuoc) throw new LoiNghiepVu("Vui lòng chọn sự kiện được phân công cho công việc");
            return;
        }
        SuKien sk = suKienRepo.findById(suKienId).orElseThrow(() -> LoiNghiepVu.khongTimThay("sự kiện"));
        if (!TrangThaiSuKien.daDuyet(sk)) {
            throw new LoiNghiepVu("Chỉ giao công việc cho sự kiện / kế hoạch đã được duyệt");
        }
        phamVi.kiemTraSuKien(auth, suKienId);
    }

    private void kiemTraNoiDung(CongViec cv) {
        if (cv.getTenCongViec() == null || cv.getTenCongViec().isBlank()) {
            throw new LoiNghiepVu("Tên công việc không được để trống");
        }
        if (cv.getTrangThai() != null && !cv.getTrangThai().isBlank() && !DS_TRANG_THAI.contains(cv.getTrangThai())) {
            throw new LoiNghiepVu("Trạng thái công việc không hợp lệ");
        }
        if (cv.getTienDo() != null && (cv.getTienDo() < 0 || cv.getTienDo() > 100)) {
            throw new LoiNghiepVu("Tiến độ phải từ 0 đến 100");
        }
        kiemTraNguoiThucHien(cv);
    }

    /** Người thực hiện (nếu có) phải là tài khoản Cán bộ đang hoạt động. */
    private void kiemTraNguoiThucHien(CongViec cv) {
        String nguoi = cv.getTenDangNhapNhanSu();
        if (nguoi.isEmpty()) return;
        TaiKhoan tk = taiKhoanRepo.findByTenDangNhap(nguoi)
                .orElseThrow(() -> new LoiNghiepVu("Người thực hiện \"" + nguoi + "\" không tồn tại"));
        if (!HangSo.CAN_BO.equals(tk.getVaiTro())) throw new LoiNghiepVu("Chỉ giao việc cho tài khoản Cán bộ");
        if (HangSo.TK_BI_KHOA.equals(tk.getTrangThai())) throw new LoiNghiepVu("Tài khoản cán bộ \"" + nguoi + "\" đang bị khóa");
    }

    private String sinhMa() {
        Set<String> daCo = new HashSet<>();
        repo.findAll().forEach(c -> daCo.add(c.getMaCv()));
        int so = 1;
        while (daCo.contains(String.format("CV%03d", so))) so++;
        return String.format("CV%03d", so);
    }

    private void dongBoTenSuKien(CongViec cv) {
        if (cv.getSuKienId() != null) {
            suKienRepo.findById(cv.getSuKienId())
                    .map(SuKien::getTenSuKien)
                    .ifPresent(cv::setTenSuKien);
        }
    }
}
