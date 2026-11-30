package com.eventmanager.backend.security;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.entity.TaiKhoan;
import com.eventmanager.backend.entity.ThongBao;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import com.eventmanager.backend.repository.ThongBaoRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Chuẩn hóa dữ liệu cũ khi khởi động (không xóa dòng nào, chạy lại nhiều lần không sao):
 * 1. Mật khẩu còn dạng chữ thường -> BCrypt (đăng nhập vẫn bằng mật khẩu cũ).
 * 2. Sự kiện có trang_thai_duyet = NULL / rỗng (chưa xác định được đã duyệt hợp lệ) -> "Chờ duyệt",
 *    Admin duyệt lại mới được công bố cho sinh viên.
 * 3. Thông báo cũ của Cán bộ ở trạng thái "Đã gửi" hoặc NULL -> "Chờ duyệt".
 * 4. Trạng thái tài khoản ghi kiểu cũ ("Hoạt động", "Bị khóa", NULL) -> HOAT_DONG / BI_KHOA
 *    để thống kê và bộ lọc trạng thái bên Admin đếm đúng.
 */
@Component
public class DongBoDuLieuCu {

    private final TaiKhoanRepository taiKhoanRepo;
    private final SuKienRepository suKienRepo;
    private final ThongBaoRepository thongBaoRepo;
    private final PasswordEncoder encoder;

    public DongBoDuLieuCu(TaiKhoanRepository taiKhoanRepo, SuKienRepository suKienRepo,
                          ThongBaoRepository thongBaoRepo, PasswordEncoder encoder) {
        this.taiKhoanRepo = taiKhoanRepo;
        this.suKienRepo = suKienRepo;
        this.thongBaoRepo = thongBaoRepo;
        this.encoder = encoder;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.HIGHEST_PRECEDENCE) // chạy trước AdminSeeder để seeder thấy trạng thái duyệt đã chuẩn hóa
    @Transactional
    public void chuanHoa() {
        int mk = 0, sk = 0, tb = 0;
        for (TaiKhoan t : taiKhoanRepo.findAll()) {
            if (t.getMatKhau() != null && !laBCrypt(t.getMatKhau())) {
                t.setMatKhau(encoder.encode(t.getMatKhau()));
                taiKhoanRepo.save(t);
                mk++;
            }
            String tt = t.getTrangThai();
            if (tt == null || tt.isBlank() || "Hoạt động".equalsIgnoreCase(tt.trim())) {
                t.setTrangThai(HangSo.TK_HOAT_DONG);
                taiKhoanRepo.save(t);
            } else if ("Bị khóa".equalsIgnoreCase(tt.trim())) {
                t.setTrangThai(HangSo.TK_BI_KHOA);
                taiKhoanRepo.save(t);
            }
        }
        for (SuKien s : suKienRepo.findAll()) {
            if (s.getTrangThaiDuyet() == null || s.getTrangThaiDuyet().isBlank()) {
                s.setTrangThaiDuyet(HangSo.CHO_DUYET);
                suKienRepo.save(s);
                sk++;
            }
        }
        for (ThongBao t : thongBaoRepo.findAll()) {
            if (t.getTrangThai() == null || t.getTrangThai().isBlank() || HangSo.TB_DA_GUI.equals(t.getTrangThai())) {
                t.setTrangThai(HangSo.CHO_DUYET);
                thongBaoRepo.save(t);
                tb++;
            }
        }
        if (mk + sk + tb > 0) {
            System.out.println("[DongBoDuLieuCu] Mã hóa " + mk + " mật khẩu, chuẩn hóa " + sk
                    + " sự kiện, " + tb + " thông báo.");
        }
    }

    public static boolean laBCrypt(String s) {
        return s != null && s.startsWith("$2") && s.length() == 60;
    }
}
