package com.eventmanager.backend;

import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.entity.DangKySuKien;
import com.eventmanager.backend.entity.SinhVien;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.entity.ThongBao;
import com.eventmanager.backend.repository.DangKySuKienRepository;
import com.eventmanager.backend.repository.SinhVienRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.repository.ThongBaoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tạo dữ liệu mẫu cho phần Sinh viên: sự kiện, hồ sơ sinh viên, lượt đăng ký và thông báo.
 * Chạy kiểu "thiếu gì thêm nấy": dòng nào đã có (theo mã sự kiện, cặp sự kiện + sinh viên)
 * thì bỏ qua, nên DB cũ cũng được bổ sung mà không bị trùng.
 * Thời gian tính theo ngày chạy để luôn có sự kiện đã diễn ra và sắp diễn ra.
 */
@Component
public class SuKienSeeder implements CommandLineRunner {

    private static final int SO_SINH_VIEN = 14;

    private final SuKienRepository suKienRepo;
    private final SinhVienRepository sinhVienRepo;
    private final DangKySuKienRepository dangKyRepo;
    private final ThongBaoRepository thongBaoRepo;

    private LocalDateTime now;
    private int soSuKienMoi, soDangKyMoi, soThongBaoMoi, soSuKienDoiNgay;

    public SuKienSeeder(SuKienRepository suKienRepo, SinhVienRepository sinhVienRepo,
                        DangKySuKienRepository dangKyRepo,
                        ThongBaoRepository thongBaoRepo) {
        this.suKienRepo = suKienRepo;
        this.sinhVienRepo = sinhVienRepo;
        this.dangKyRepo = dangKyRepo;
        this.thongBaoRepo = thongBaoRepo;
    }

    // Tắt bằng app.seed-demo=false khi chạy với dữ liệu thật
    @Value("${app.seed-demo:true}")
    private boolean seedDemo;

    @Override
    public void run(String... args) {
        if (!seedDemo) return;
        now = LocalDateTime.now().withHour(8).withMinute(0).withSecond(0).withNano(0);
        soSuKienMoi = soDangKyMoi = soThongBaoMoi = soSuKienDoiNgay = 0;

        taoHoSoSinhVien();

        // ---------- Sự kiện đã diễn ra ----------
        SuKien sk8 = taoSuKien("SK008", "Hội trại Liên chi đoàn CNTT", "Khuôn viên EPU", -45, 300, "Đã kết thúc",
                "Hội trại 2 ngày gồm cắm trại, trò chơi lớn, thi nấu ăn và đêm lửa trại giữa các chi đoàn.");
        SuKien sk9 = taoSuKien("SK009", "Tọa đàm Kỹ năng viết CV và phỏng vấn IT", "Hội trường tầng 5 nhà M", -30, 120, "Đã kết thúc",
                "Chuyên gia tuyển dụng chia sẻ cách viết CV, chuẩn bị portfolio và trả lời phỏng vấn kỹ thuật.");
        SuKien sk10 = taoSuKien("SK010", "Ngày hội việc làm ngành CNTT", "Sảnh nhà A - EPU", -14, 500, "Đã kết thúc",
                "Gặp gỡ hơn 20 doanh nghiệp công nghệ, phỏng vấn thực tập và việc làm tại chỗ.");
        SuKien sk1 = taoSuKien("SK001", "Ngày hội hiến máu tình nguyện", "Sảnh nhà A - EPU", -20, 200, "Đã kết thúc",
                "Chương trình hiến máu \"Giọt hồng EPU\" phối hợp cùng Viện Huyết học - Truyền máu Trung ương.");
        SuKien sk2 = taoSuKien("SK002", "Hội thảo AI và ứng dụng", "Hội trường tầng 5 nhà M", -7, 150, "Đã kết thúc",
                "Giới thiệu xu hướng trí tuệ nhân tạo, mô hình ngôn ngữ lớn và ứng dụng trong ngành điện.");
        SuKien sk11 = taoSuKien("SK011", "Chủ nhật xanh - dọn vệ sinh khuôn viên", "Khuôn viên EPU", -3, 80, "Đã kết thúc",
                "Đoàn viên cùng dọn vệ sinh, trồng cây xanh quanh khuôn viên trường.");

        // ---------- Sự kiện sắp diễn ra ----------
        taoSuKien("SK007", "Đêm nhạc chào tân sinh viên", "Sân trường EPU", 3, 2, "Sắp diễn ra",
                "Đêm nhạc chào đón tân sinh viên khóa mới (chỉ 2 chỗ để thử trường hợp hết chỗ).");
        SuKien sk3 = taoSuKien("SK003", "Giải bóng đá Liên chi đoàn CNTT", "Sân bóng EPU", 5, 120, "Sắp diễn ra",
                "Giải bóng đá nam giữa các chi đoàn khoa CNTT, đăng ký theo cá nhân để cổ vũ hoặc thi đấu.");
        SuKien sk12 = taoSuKien("SK012", "Seminar An toàn thông tin cho sinh viên", "Phòng hội thảo nhà E", 7, 100, "Sắp diễn ra",
                "Nhận diện lừa đảo trực tuyến, bảo vệ tài khoản và dữ liệu cá nhân.");
        SuKien sk4 = taoSuKien("SK004", "Workshop Lập trình Java Spring Boot", "Phòng máy B305", 10, 40, "Sắp diễn ra",
                "Thực hành xây dựng REST API với Spring Boot, JPA và MySQL.");
        taoSuKien("SK015", "Tham quan doanh nghiệp phần mềm", "Khu CNC Hòa Lạc", 12, 30, "Đã hủy",
                "Chuyến tham quan bị hủy do doanh nghiệp thay đổi lịch đón đoàn.");
        SuKien sk13 = taoSuKien("SK013", "Cuộc thi Hackathon EPU", "Phòng máy B301-B305", 14, 50, "Sắp diễn ra",
                "Thi lập trình 24 giờ theo đội 3-5 người, chủ đề chuyển đổi số ngành năng lượng.");
        SuKien sk5 = taoSuKien("SK005", "Chiến dịch Mùa hè xanh - tập huấn", "Hội trường nhà E", 18, 100, "Sắp diễn ra",
                "Tập huấn kỹ năng cho tình nguyện viên trước chiến dịch Mùa hè xanh.");
        SuKien sk6 = taoSuKien("SK006", "Cuộc thi Olympic Tin học", "Phòng máy B301-B303", 25, 60, "Sắp diễn ra",
                "Vòng loại cấp trường, chọn đội tuyển tham dự Olympic Tin học sinh viên toàn quốc.");
        SuKien sk14 = taoSuKien("SK014", "Giao lưu văn nghệ chào mừng 20/11", "Hội trường nhà E", 30, 250, "Sắp diễn ra",
                "Chương trình văn nghệ tri ân thầy cô nhân ngày Nhà giáo Việt Nam.");

        // hocsinh01 dùng để demo: đã tham gia 4 sự kiện cũ, đăng ký 1 sự kiện sắp tới (hủy được)
        taoDangKy(sk1, "hocsinh01", HangSo.DK_DA_THAM_GIA);
        taoDangKy(sk2, "hocsinh01", HangSo.DK_DA_THAM_GIA);
        taoDangKy(sk4, "hocsinh01", HangSo.DK_DA_DANG_KY);
        taoDangKy(sk9, "hocsinh01", HangSo.DK_DA_THAM_GIA);
        taoDangKy(sk10, "hocsinh01", HangSo.DK_DA_THAM_GIA);

        // Các sinh viên còn lại: trạng thái sinh theo công thức cố định để lần chạy nào cũng giống nhau
        List<SuKien> daDienRa = List.of(sk8, sk9, sk10, sk1, sk2, sk11);
        List<SuKien> sapDienRa = List.of(sk3, sk12, sk4, sk13, sk5, sk6, sk14);
        for (int i = 2; i <= SO_SINH_VIEN; i++) {
            String sv = tenDangNhap(i);
            for (int j = 0; j < daDienRa.size(); j++) {
                if ((i + j) % 3 != 0) {
                    taoDangKy(daDienRa.get(j), sv, (i * (j + 1)) % 5 == 0 ? HangSo.DK_VANG_MAT : HangSo.DK_DA_THAM_GIA);
                }
            }
            for (int j = 0; j < sapDienRa.size(); j++) {
                if ((i + j) % 3 == 0) {
                    taoDangKy(sapDienRa.get(j), sv, (i + 2 * j) % 5 == 0 ? HangSo.DK_DA_HUY : HangSo.DK_DA_DANG_KY);
                }
            }
        }

        // Thông báo mẫu để thấy liên kết Admin duyệt -> Sinh viên xem.
        // Sinh viên chỉ thấy TBSV01, TBSV02 (đã đăng, gửi tất cả / sinh viên);
        // TBSV03 gửi riêng cán bộ nên sinh viên không thấy.
        taoThongBao("TBSV01", "Mở đăng ký Cuộc thi Hackathon EPU", "Tất cả người tham gia", "Đã đăng", -2,
                "Liên Chi đoàn CNTT mở đăng ký Cuộc thi Hackathon EPU. Các bạn đăng ký trong mục Tra cứu sự kiện trước ngày thi 3 ngày.");
        taoThongBao("TBSV02", TBSV02_TIEU_DE, "Sinh viên", "Đã đăng", -1, TBSV02_NOI_DUNG);
        doiThongBaoDanhGiaCu();
        taoThongBao("TBSV03", "Họp phân công hậu cần Hackathon", "Cán bộ sự kiện", "Đã đăng", -1,
                "Cán bộ phụ trách có mặt tại văn phòng Liên Chi đoàn lúc 17h để phân công nhiệm vụ.");
        // Thu gọn phạm vi đề tài: đã ẩn Cán bộ soạn thông báo gửi duyệt -> bỏ thông báo mẫu "Chờ duyệt" TBSV04.
        // taoThongBao("TBSV04", "Thay đổi địa điểm Seminar An toàn thông tin", "Sinh viên", "Chờ duyệt", 0,
        //         "Seminar chuyển sang Hội trường nhà M (chờ Admin duyệt trước khi gửi tới sinh viên).");

        System.out.println("[SuKienSeeder] Đã thêm " + soSuKienMoi + " sự kiện, " + soDangKyMoi
                + " lượt đăng ký, " + soThongBaoMoi + " thông báo mẫu; dời ngày " + soSuKienDoiNgay + " sự kiện sắp tới.");
    }

    // Bỏ qua nếu đã có thông báo cùng mã (không ghi đè thông báo nhóm đã sửa)
    private static final String TBSV02_TIEU_DE = "Nhắc nhở kiểm tra lịch sự kiện đã đăng ký";
    private static final String TBSV02_NOI_DUNG = "Các bạn vào mục Sự kiện của tôi để xem lịch và trạng thái tham gia. "
            + "Không tham gia được thì hủy đăng ký trước khi sự kiện bắt đầu để nhường chỗ cho bạn khác.";

    // Đã bỏ chức năng đánh giá: DB cũ còn TBSV02 "Nhắc nhở đánh giá..." -> đổi sang nội dung mới
    private void doiThongBaoDanhGiaCu() {
        thongBaoRepo.findByMaThongBao("TBSV02")
                .filter(tb -> tb.getTieuDe() != null && tb.getTieuDe().contains("đánh giá"))
                .ifPresent(tb -> {
                    tb.setTieuDe(TBSV02_TIEU_DE);
                    tb.setNoiDung(TBSV02_NOI_DUNG);
                    thongBaoRepo.save(tb);
                });
    }

    private void taoThongBao(String ma, String tieuDe, String doiTuong, String trangThai, int soNgay, String noiDung) {
        if (thongBaoRepo.findByMaThongBao(ma).isPresent()) return;
        ThongBao tb = new ThongBao();
        tb.setMaThongBao(ma);
        tb.setTieuDe(tieuDe);
        tb.setNoiDung(noiDung);
        tb.setDoiTuong(doiTuong);
        tb.setTrangThai(trangThai);
        tb.setNgayGui(now.toLocalDate().plusDays(soNgay));
        tb.setNguoiTao("canbo01");
        if ("Đã đăng".equals(trangThai)) tb.setNgayDang(now.plusDays(soNgay).plusHours(2));
        thongBaoRepo.save(tb);
        soThongBaoMoi++;
    }

    private void taoHoSoSinhVien() {
        if (sinhVienRepo.count() > 0) return;
        String[] hoTen = {"Nguyễn Văn An", "Trần Thị Bình", "Lê Hoàng Cường", "Phạm Thị Dung", "Võ Minh Đức",
                "Bùi Thị Em", "Đặng Văn Phúc", "Hoàng Thị Giang", "Ngô Văn Hùng", "Vũ Thị Hương",
                "Đỗ Văn Khánh", "Nguyễn Thị Lan", "Trần Văn Minh", "Lê Thị Mai"};
        for (int i = 1; i <= hoTen.length; i++) {
            SinhVien sv = new SinhVien();
            sv.setTenDangNhap(tenDangNhap(i));
            sv.setMaSinhVien("2281" + String.format("%06d", 10000 + i));
            sv.setHoTen(hoTen[i - 1]);
            sv.setNgaySinh(LocalDate.of(2004, (i % 12) + 1, (i % 28) + 1));
            sv.setLop("D17CNPM" + ((i % 3) + 1));
            sv.setEmail(tenDangNhap(i) + "@epu.edu.vn");
            sv.setSoDienThoai("09012345" + String.format("%02d", i));
            sinhVienRepo.save(sv);
        }
        System.out.println("[SuKienSeeder] Đã tạo hồ sơ cho 14 sinh viên.");
    }

    // Đã có sự kiện cùng mã thì dùng lại, không ghi đè
    /** Sự kiện đã có lượt "Đã tham gia" / "Vắng mặt" thì không dời ngày. */
    private boolean daCoDiemDanh(Long suKienId) {
        return dangKyRepo.findBySuKienId(suKienId).stream().anyMatch(d ->
                HangSo.DK_DA_THAM_GIA.equals(d.getTrangThai()) || HangSo.DK_VANG_MAT.equals(d.getTrangThai()));
    }

    private SuKien taoSuKien(String ma, String ten, String diaDiem, int soNgayTuHomNay, int soLuong,
                             String trangThai, String moTa) {
        SuKien daCo = suKienRepo.findByMaSuKien(ma).orElse(null);
        if (daCo != null) {
            // DongBoDuLieuCu chuyển sự kiện có trang_thai_duyet NULL -> "Chờ duyệt", làm sự kiện mẫu cũ bị ẩn với sinh viên.
            // Sự kiện mẫu do hệ thống tạo (không có người lập) thì duyệt lại; kế hoạch thật của cán bộ giữ nguyên.
            boolean doiLai = false;
            boolean suKienMau = daCo.getNguoiTao() == null || daCo.getNguoiTao().isBlank();
            if (HangSo.CHO_DUYET.equals(daCo.getTrangThaiDuyet()) && suKienMau) {
                daCo.setTrangThaiDuyet(HangSo.DA_DUYET);
                doiLai = true;
            }
            // Sự kiện mẫu "sắp diễn ra" được tạo từ lâu nên đã qua ngày -> dời lại sau hôm nay (giữ khoảng cách ngày ban đầu)
            // để lúc demo sinh viên vẫn đăng ký / hủy được. Sự kiện đã có điểm danh thì giữ nguyên.
            if (soNgayTuHomNay > 0 && suKienMau && daCo.getThoiGianBatDau() != null
                    && daCo.getThoiGianBatDau().isBefore(LocalDateTime.now()) && !daCoDiemDanh(daCo.getId())) {
                LocalDateTime batDau = now.plusDays(soNgayTuHomNay);
                daCo.setThoiGianBatDau(batDau);
                daCo.setThoiGianKetThuc(batDau.plusHours(4));
                soSuKienDoiNgay++;
                doiLai = true;
            }
            return doiLai ? suKienRepo.save(daCo) : daCo;
        }
        return suKienRepo.findByMaSuKien(ma).orElseGet(() -> {
            LocalDateTime batDau = now.plusDays(soNgayTuHomNay);
            SuKien sk = new SuKien();
            sk.setMaSuKien(ma);
            sk.setTenSuKien(ten);
            sk.setMoTa(moTa);
            sk.setDiaDiem(diaDiem);
            sk.setThoiGianBatDau(batDau);
            sk.setThoiGianKetThuc(batDau.plusHours(4));
            sk.setSoLuongToiDa(soLuong);
            sk.setDonViToChuc("Liên Chi đoàn CNTT");
            sk.setTrangThai(trangThai);
            sk.setTrangThaiDuyet(HangSo.DA_DUYET); // dữ liệu mẫu do hệ thống tạo: coi là đã duyệt
            soSuKienMoi++;
            return suKienRepo.save(sk);
        });
    }

    // Bỏ qua nếu sinh viên đã có đăng ký với sự kiện này, hoặc sự kiện đã đủ chỗ
    private void taoDangKy(SuKien sk, String tenDangNhap, String trangThai) {
        if (dangKyRepo.findBySuKienIdAndTenDangNhap(sk.getId(), tenDangNhap).isPresent()) return;
        boolean giuCho = !HangSo.DK_DA_HUY.equals(trangThai);
        if (giuCho && sk.getSoLuongToiDa() != null
                && dangKyRepo.countBySuKienIdAndTrangThaiNot(sk.getId(), HangSo.DK_DA_HUY) >= sk.getSoLuongToiDa()) {
            return;
        }

        DangKySuKien dk = new DangKySuKien();
        dk.setSuKienId(sk.getId());
        dk.setTenDangNhap(tenDangNhap);
        // Đăng ký trước ngày diễn ra vài ngày, và không muộn hơn hôm qua
        LocalDateTime ngay = sk.getThoiGianBatDau().minusDays(3 + Math.abs(tenDangNhap.hashCode()) % 5);
        dk.setNgayDangKy(ngay.isAfter(now.minusDays(1)) ? now.minusDays(1) : ngay);
        dk.setTrangThai(trangThai);
        dangKyRepo.save(dk);
        soDangKyMoi++;
    }

    private static String tenDangNhap(int i) {
        return "hocsinh" + String.format("%02d", i);
    }
}
