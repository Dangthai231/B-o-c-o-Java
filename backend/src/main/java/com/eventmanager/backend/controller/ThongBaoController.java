package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.DuLieu;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.service.ThongBaoAdminService;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ThongBaoController {

    @Autowired
    private ThongBaoAdminService thongBaoAdminService;

    // Thông báo người đang đăng nhập nhận được: chỉ "Đã đăng" và đúng đối tượng theo vai trò.
    @GetMapping("/api/thong-bao/nhan")
    public List<Map<String, Object>> nhanDuoc(Authentication auth) {
        String vaiTro = PhamVi.laAdmin(auth) ? HangSo.ADMIN
                : PhamVi.co(auth, HangSo.CAN_BO) ? HangSo.CAN_BO : HangSo.HOC_SINH;
        return thongBaoAdminService.nhanDuoc(vaiTro, PhamVi.ten(auth));
    }

    @GetMapping("/api/admin/thong-bao")
    public List<Map<String, Object>> danhSach(@RequestParam(defaultValue = "") String trangThai,
                                              @RequestParam(defaultValue = "") String tuKhoa) {
        return thongBaoAdminService.danhSach(trangThai, tuKhoa);
    }

    @GetMapping("/api/admin/thong-bao/dem")
    public Map<String, Long> dem() {
        return thongBaoAdminService.demTheoTrangThai();
    }

    @GetMapping("/api/admin/thong-bao/{id}")
    public Map<String, Object> chiTiet(@PathVariable Long id) {
        return thongBaoAdminService.chiTiet(id);
    }

    // Body: {tieuDe, noiDung, doiTuong}
    @PostMapping("/api/admin/thong-bao")
    public Map<String, Object> taoMoi(@RequestBody Map<String, Object> body,
                                      @RequestParam(defaultValue = "false") boolean guiNgay,
                                      Authentication auth) {
        // Người tạo lấy từ token
        return thongBaoAdminService.taoMoi(body, PhamVi.ten(auth), guiNgay);
    }

    @PutMapping("/api/admin/thong-bao/{id}")
    public Map<String, Object> capNhatAdmin(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return thongBaoAdminService.capNhat(id, body);
    }

    @PutMapping("/api/admin/thong-bao/{id}/duyet")
    public Map<String, String> duyet(@PathVariable Long id) {
        thongBaoAdminService.duyet(id);
        return Map.of("message", "Duyệt thông báo thành công");
    }

    @PutMapping("/api/admin/thong-bao/{id}/tu-choi")
    public Map<String, String> tuChoi(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        thongBaoAdminService.tuChoi(id, DuLieu.chuoi(body, "lyDo"));
        return Map.of("message", "Đã từ chối thông báo");
    }

    @PutMapping("/api/admin/thong-bao/{id}/dang")
    public Map<String, String> dang(@PathVariable Long id) {
        thongBaoAdminService.dang(id);
        return Map.of("message", "Đăng thông báo thành công");
    }

    @PutMapping("/api/admin/thong-bao/{id}/go")
    public Map<String, String> go(@PathVariable Long id) {
        thongBaoAdminService.go(id);
        return Map.of("message", "Gỡ thông báo thành công");
    }
}
