package com.eventmanager.backend;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.entity.TaiKhoan;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tạo tài khoản khi bảng tai_khoan đang trống.
 * - app.seed-demo=true (mặc định): 30 tài khoản mẫu để demo (1 ADMIN, 15 CAN_BO, 14 HOC_SINH),
 *   khóa sẵn canbo15 để thấy trạng thái "Bị khóa".
 * - app.seed-demo=false: chỉ tạo 1 tài khoản "admin" với mật khẩu lấy từ app.admin-mat-khau (nếu có cấu hình).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final TaiKhoanRepository taiKhoanRepository;
    private final PasswordEncoder encoder;
    private final boolean seedDemo;
    private final String matKhauAdmin;

    public DataSeeder(TaiKhoanRepository taiKhoanRepository, PasswordEncoder encoder,
                      @Value("${app.seed-demo:true}") boolean seedDemo,
                      @Value("${app.admin-mat-khau:}") String matKhauAdmin) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.encoder = encoder;
        this.seedDemo = seedDemo;
        this.matKhauAdmin = matKhauAdmin;
    }

    @Override
    public void run(String... args) {
        if (taiKhoanRepository.count() > 0) {
            System.out.println("[DataSeeder] Bảng tai_khoan đã có dữ liệu, bỏ qua seeding.");
            return;
        }
        if (!seedDemo) {
            taoAdminDauTien();
            return;
        }

        List<TaiKhoan> danhSachTaiKhoan = new ArrayList<>();
        danhSachTaiKhoan.add(taiKhoan("admin", "admin123", HangSo.ADMIN));
        for (int i = 1; i <= 15; i++) {
            TaiKhoan cb = taiKhoan(String.format("canbo%02d", i), "canbo123", HangSo.CAN_BO);
            // Dữ liệu mẫu: khóa sẵn 1 tài khoản cán bộ do seeder tạo ra
            if (i == 15) cb.setTrangThai(HangSo.TK_BI_KHOA);
            danhSachTaiKhoan.add(cb);
        }
        for (int i = 1; i <= 14; i++) {
            danhSachTaiKhoan.add(taiKhoan(String.format("hocsinh%02d", i), "hs123", HangSo.HOC_SINH));
        }

        taiKhoanRepository.saveAll(danhSachTaiKhoan);
        System.out.println("[DataSeeder] Đã tạo " + danhSachTaiKhoan.size() + " tài khoản mẫu (1 ADMIN, 15 CAN_BO, 14 HOC_SINH).");
    }

    /** Không dùng dữ liệu demo: chỉ tạo admin khi có mật khẩu cấu hình (không dùng mật khẩu mặc định). */
    private void taoAdminDauTien() {
        if (matKhauAdmin == null || matKhauAdmin.trim().length() < 6) {
            System.out.println("[DataSeeder] CSDL chưa có tài khoản. Đặt app.admin-mat-khau (>= 6 ký tự) để tạo tài khoản admin.");
            return;
        }
        TaiKhoan admin = taiKhoan("admin", matKhauAdmin.trim(), HangSo.ADMIN);
        admin.setNgayTao(LocalDateTime.now());
        taiKhoanRepository.save(admin);
        System.out.println("[DataSeeder] Đã tạo tài khoản admin.");
    }

    private TaiKhoan taiKhoan(String ten, String matKhau, String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(ten);
        tk.setMatKhau(encoder.encode(matKhau)); // lưu BCrypt ngay, không lưu mật khẩu dạng chữ thường
        tk.setVaiTro(vaiTro);
        tk.setTrangThai(HangSo.TK_HOAT_DONG);
        return tk; // ngày tạo / họ tên mẫu do AdminSeeder bổ sung
    }
}
