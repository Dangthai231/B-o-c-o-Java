package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.TrangThaiSuKien;
import com.eventmanager.backend.admin.common.DuLieu;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.service.SuKienAdminService;
import com.eventmanager.backend.admin.service.ThongBaoAdminService;
import com.eventmanager.backend.entity.CongViec;
import com.eventmanager.backend.entity.PhanCong;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.repository.CongViecRepository;
import com.eventmanager.backend.repository.DangKySuKienRepository;
import com.eventmanager.backend.repository.PhanCongRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * API riêng của Cán bộ phụ trách sự kiện. Mọi dữ liệu đều giới hạn theo người đang đăng nhập:
 * sự kiện được Admin phân công, thông báo và kế hoạch do chính cán bộ tạo.
 */
@RestController
@RequestMapping("/api/can-bo")
public class CanBoController {

    private final PhamVi phamVi;
    private final SuKienRepository suKienRepo;
    private final PhanCongRepository phanCongRepo;
    private final DangKySuKienRepository dangKyRepo;
    private final CongViecRepository congViecRepo;
    private final ThongBaoAdminService thongBaoService;
    private final SuKienAdminService suKienService;

    public CanBoController(PhamVi phamVi, SuKienRepository suKienRepo, PhanCongRepository phanCongRepo,
                           DangKySuKienRepository dangKyRepo, CongViecRepository congViecRepo,
                           ThongBaoAdminService thongBaoService, SuKienAdminService suKienService) {
        this.phamVi = phamVi;
        this.suKienRepo = suKienRepo;
        this.phanCongRepo = phanCongRepo;
        this.dangKyRepo = dangKyRepo;
        this.congViecRepo = congViecRepo;
        this.thongBaoService = thongBaoService;
        this.suKienService = suKienService;
    }

    // ---------- Sự kiện được phân công ----------

    @GetMapping("/su-kien")
    public List<Map<String, Object>> suKienDuocGiao(Authentication auth) {
        String ten = PhamVi.ten(auth);
        Set<Long> ids = phamVi.suKienDuocGiao(ten);
        Map<Long, String> vaiTro = new HashMap<>();
        for (PhanCong pc : phanCongRepo.findByTenDangNhap(ten)) vaiTro.put(pc.getSuKienId(), pc.getVaiTroPhuTrach());
        List<Map<String, Object>> kq = new ArrayList<>();
        suKienRepo.findAllById(ids).stream()
                .sorted(Comparator.comparing(SuKien::getThoiGianBatDau, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(sk -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", sk.getId());
                    m.put("maSuKien", sk.getMaSuKien());
                    m.put("tenSuKien", sk.getTenSuKien());
                    m.put("diaDiem", sk.getDiaDiem());
                    m.put("thoiGianBatDau", sk.getThoiGianBatDau());
                    m.put("thoiGianKetThuc", sk.getThoiGianKetThuc());
                    m.put("soLuongToiDa", sk.getSoLuongToiDa());
                    m.put("soDaDangKy", dangKyRepo.countBySuKienIdAndTrangThaiNot(sk.getId(), DangKyController.DA_HUY));
                    m.put("trangThai", TrangThaiSuKien.hienTai(sk));
                    m.put("vaiTroPhuTrach", DuLieu.khongNull(vaiTro.get(sk.getId())));
                    kq.add(m);
                });
        return kq;
    }

    // ---------- Trang chủ cán bộ (số liệu theo phạm vi được giao) ----------

    @GetMapping("/tong-quan")
    public Map<String, Object> tongQuan(Authentication auth) {
        String ten = PhamVi.ten(auth);
        Set<Long> ids = phamVi.suKienDuocGiao(ten);
        List<SuKien> ds = suKienRepo.findAllById(ids);
        LocalDateTime now = LocalDateTime.now();

        long luotDangKy = 0;
        for (Long id : ids) luotDangKy += dangKyRepo.countBySuKienIdAndTrangThaiNot(id, DangKyController.DA_HUY);
        long keHoachCho = suKienRepo.findAll().stream()
                .filter(sk -> ten.equals(sk.getNguoiTao()) && HangSo.CHO_DUYET.equals(TrangThaiSuKien.duyet(sk))).count();
        long thongBaoCho = thongBaoService.cuaCanBo(ten).stream()
                .filter(tb -> HangSo.CHO_DUYET.equals(tb.get("trangThai"))).count();
        long viecQuaHan = congViecRepo.findAll().stream()
                .filter(cv -> CongViecController.trongPhamVi(cv, ten, ids) && cv.isQuaHan()).count();

        List<SuKien> sapDienRa = ds.stream()
                .filter(sk -> sk.getThoiGianBatDau() != null && sk.getThoiGianBatDau().isAfter(now))
                .filter(sk -> !HangSo.SK_DA_HUY.equals(sk.getTrangThai()))
                .sorted(Comparator.comparing(SuKien::getThoiGianBatDau))
                .toList();
        List<Map<String, Object>> sapToi = new ArrayList<>();
        sapDienRa.stream().limit(5)
                .forEach(sk -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", sk.getId());
                    m.put("tenSuKien", sk.getTenSuKien());
                    m.put("diaDiem", DuLieu.khongNull(sk.getDiaDiem()));
                    m.put("thoiGianBatDau", DuLieu.dinhDang(sk.getThoiGianBatDau()));
                    m.put("soDangKy", dangKyRepo.countBySuKienIdAndTrangThaiNot(sk.getId(), DangKyController.DA_HUY));
                    m.put("soLuongToiDa", sk.getSoLuongToiDa() == null ? 0 : sk.getSoLuongToiDa());
                    sapToi.add(m);
                });

        Map<String, Object> kq = new LinkedHashMap<>();
        kq.put("luotDangKy", luotDangKy);      // thẻ 1: lượt đăng ký trong các sự kiện được giao
        kq.put("tongSuKien", ids.size());     // thẻ 2: sự kiện được giao
        kq.put("suKienSapDienRa", sapDienRa.size());
        kq.put("thongBaoDaDang", thongBaoService.nhanDuoc(HangSo.CAN_BO).size()); // thẻ 4: thông báo nhận được
        kq.put("keHoachChoDuyet", keHoachCho);
        kq.put("thongBaoChoDuyet", thongBaoCho);
        kq.put("congViecQuaHan", viecQuaHan);  // ô 3: công việc quá hạn
        kq.put("tongViecCanXuLy", keHoachCho + thongBaoCho + viecQuaHan);
        kq.put("suKienSapToi", sapToi);
        return kq;
    }

    // ---------- Thông báo do cán bộ tạo ----------

    @GetMapping("/thong-bao")
    public List<Map<String, Object>> thongBaoCuaToi(Authentication auth) {
        return thongBaoService.cuaCanBo(PhamVi.ten(auth));
    }

    @PostMapping("/thong-bao")
    public Map<String, Object> taoThongBao(@RequestBody Map<String, Object> body,
                                           @RequestParam(defaultValue = "false") boolean gui, Authentication auth) {
        return thongBaoService.canBoTao(body, PhamVi.ten(auth), gui);
    }

    @PutMapping("/thong-bao/{id}")
    public Map<String, Object> suaThongBao(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                           @RequestParam(defaultValue = "false") boolean gui, Authentication auth) {
        return thongBaoService.canBoSua(id, body, PhamVi.ten(auth), gui);
    }

    @DeleteMapping("/thong-bao/{id}")
    public Map<String, String> xoaThongBao(@PathVariable Long id, Authentication auth) {
        thongBaoService.canBoXoa(id, PhamVi.ten(auth));
        return Map.of("message", "Đã xóa thông báo");
    }

    // ---------- Kế hoạch sự kiện do cán bộ lập ----------

    @GetMapping("/ke-hoach")
    public List<Map<String, Object>> keHoachCuaToi(Authentication auth) {
        return suKienService.keHoachCuaCanBo(PhamVi.ten(auth));
    }

    @PostMapping("/ke-hoach")
    public Map<String, Object> taoKeHoach(@RequestBody Map<String, Object> body,
                                          @RequestParam(defaultValue = "false") boolean gui, Authentication auth) {
        return suKienService.canBoTaoKeHoach(body, PhamVi.ten(auth), gui);
    }

    @PutMapping("/ke-hoach/{id}")
    public Map<String, Object> suaKeHoach(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                          @RequestParam(defaultValue = "false") boolean gui, Authentication auth) {
        return suKienService.canBoSuaKeHoach(id, body, PhamVi.ten(auth), gui);
    }

    @DeleteMapping("/ke-hoach/{id}")
    public Map<String, String> xoaKeHoach(@PathVariable Long id, Authentication auth) {
        suKienService.canBoXoaKeHoach(id, PhamVi.ten(auth));
        return Map.of("message", "Đã xóa kế hoạch");
    }
}
