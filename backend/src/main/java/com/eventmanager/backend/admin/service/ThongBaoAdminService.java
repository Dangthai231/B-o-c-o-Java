package com.eventmanager.backend.admin.service;

import com.eventmanager.backend.admin.common.DuLieu;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.common.LoiNghiepVu;
import com.eventmanager.backend.entity.ThongBao;
import com.eventmanager.backend.repository.ThongBaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Ctr_TaoThongBao, Ctr_DuyetTB, Ctr_DangTB, Ctr_CapNhatTB, Ctr_QuanLyTB.
 *
 * Vòng đời một thông báo:
 *   Chờ duyệt --(Duyệt)--> Đã duyệt --(Đăng)--> Đã đăng --(Gỡ)--> Đã gỡ
 *        \--(Từ chối)--> Từ chối --(Sửa lại)--> Chờ duyệt
 * Cán bộ có thêm "Nháp" (chỉ người tạo thấy). Người nhận chỉ thấy thông báo "Đã đăng".
 */
@Service
public class ThongBaoAdminService {

    private final ThongBaoRepository repo;
    private final com.eventmanager.backend.repository.TaiKhoanRepository taiKhoanRepo;

    public ThongBaoAdminService(ThongBaoRepository repo,
                                com.eventmanager.backend.repository.TaiKhoanRepository taiKhoanRepo) {
        this.repo = repo;
        this.taiKhoanRepo = taiKhoanRepo;
    }

    /** "Đã gửi" là trạng thái phần Cán bộ đang dùng -> Admin hiểu là đang chờ duyệt. */
    public static String trangThaiChuan(ThongBao tb) {
        String tt = tb.getTrangThai();
        if (DuLieu.rong(tt) || HangSo.TB_DA_GUI.equals(tt)) return HangSo.CHO_DUYET;
        return tt;
    }

    public List<Map<String, Object>> danhSach(String trangThai, String tuKhoa) {
        String kw = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase(Locale.ROOT);
        List<ThongBao> ds = new ArrayList<>(repo.findAll());
        ds.sort(Comparator.comparing(ThongBao::getId).reversed());

        List<Map<String, Object>> kq = new ArrayList<>();
        for (ThongBao tb : ds) {
            if (HangSo.TB_NHAP.equals(trangThaiChuan(tb))) continue; // bản nháp của cán bộ chưa gửi Admin
            if (!DuLieu.rong(trangThai) && !trangThai.equals(trangThaiChuan(tb))) continue;
            String timTrong = (DuLieu.khongNull(tb.getTieuDe()) + " " + DuLieu.khongNull(tb.getMaThongBao())
                    + " " + DuLieu.khongNull(tb.getDoiTuong())).toLowerCase(Locale.ROOT);
            if (!kw.isEmpty() && !timTrong.contains(kw)) continue;
            kq.add(sangMap(tb));
        }
        return kq;
    }

    /** Đếm theo từng trạng thái -> hiển thị số trên các tab. */
    public Map<String, Long> demTheoTrangThai() {
        Map<String, Long> dem = new LinkedHashMap<>();
        for (String tt : List.of(HangSo.CHO_DUYET, HangSo.DA_DUYET, HangSo.TB_DA_DANG, HangSo.TU_CHOI, HangSo.TB_DA_GO)) {
            dem.put(tt, 0L);
        }
        for (ThongBao tb : repo.findAll()) {
            if (HangSo.TB_NHAP.equals(trangThaiChuan(tb))) continue;
            dem.merge(trangThaiChuan(tb), 1L, Long::sum);
        }
        return dem;
    }

    // ==================== PHÂN PHỐI CHO NGƯỜI NHẬN ====================

    /** Đối tượng nhận của từng vai trò (khớp các lựa chọn trên form soạn thông báo). */
    public static boolean danhChoVaiTro(String doiTuong, String vaiTro) {
        String dt = doiTuong == null ? "" : doiTuong.trim();
        if (dt.isEmpty() || dt.startsWith("Tất cả")) return true;
        if (HangSo.HOC_SINH.equals(vaiTro)) return dt.equals("Sinh viên");
        if (HangSo.CAN_BO.equals(vaiTro)) return dt.equals("Cán bộ sự kiện") || dt.equals("Ban tổ chức");
        return HangSo.ADMIN.equals(vaiTro);
    }

    /** Danh sách người được chọn đích danh (rỗng = gửi theo nhóm). */
    public static List<String> dsNguoiNhan(ThongBao tb) {
        List<String> kq = new ArrayList<>();
        if (tb.getNguoiNhan() == null) return kq;
        for (String t : tb.getNguoiNhan().split(",")) if (!t.isBlank()) kq.add(t.trim());
        return kq;
    }

    /** Có chọn đích danh thì chỉ những người đó nhận; không thì nhận theo nhóm (doiTuong). */
    public static boolean danhCho(ThongBao tb, String vaiTro, String tenDangNhap) {
        List<String> ds = dsNguoiNhan(tb);
        if (!ds.isEmpty()) return tenDangNhap != null && ds.contains(tenDangNhap);
        return danhChoVaiTro(tb.getDoiTuong(), vaiTro);
    }

    /** Thông báo người dùng nhận được: chỉ thông báo "Đã đăng" và gửi tới đúng người. */
    public List<Map<String, Object>> nhanDuoc(String vaiTro, String tenDangNhap) {
        List<ThongBao> ds = new ArrayList<>();
        for (ThongBao tb : repo.findAll()) {
            if (HangSo.TB_DA_DANG.equals(trangThaiChuan(tb)) && danhCho(tb, vaiTro, tenDangNhap)) ds.add(tb);
        }
        ds.sort(Comparator.comparing((ThongBao t) -> t.getNgayDang() == null ? LocalDateTime.MIN : t.getNgayDang()).reversed());
        List<Map<String, Object>> kq = new ArrayList<>();
        for (ThongBao tb : ds) {
            Map<String, Object> m = sangMap(tb);
            m.put("ngay", tb.getNgayDang()); // dạng ISO cho phần Sinh viên
            kq.add(m);
        }
        return kq;
    }

    // ==================== THÔNG BÁO DO CÁN BỘ TẠO ====================

    public List<Map<String, Object>> cuaCanBo(String tenDangNhap) {
        List<Map<String, Object>> kq = new ArrayList<>();
        repo.findAll().stream()
                .filter(tb -> tenDangNhap.equals(tb.getNguoiTao()))
                .sorted(Comparator.comparing(ThongBao::getId).reversed())
                .forEach(tb -> kq.add(sangMap(tb)));
        return kq;
    }

    /** gui = true: gửi Admin xét duyệt ("Chờ duyệt"); false: lưu "Nháp". */
    @Transactional
    public Map<String, Object> canBoTao(Map<String, Object> body, String tenDangNhap, boolean gui) {
        ThongBao tb = new ThongBao();
        ganVaKiemTra(tb, body);
        tb.setMaThongBao(sinhMa());
        tb.setTrangThai(gui ? HangSo.CHO_DUYET : HangSo.TB_NHAP);
        tb.setNgayGui(LocalDate.now());
        tb.setNguoiTao(tenDangNhap);
        return sangMap(repo.save(tb));
    }

    /** Cán bộ chỉ sửa thông báo của mình khi đang Nháp / Chờ duyệt / Từ chối. Sửa bản bị từ chối rồi gửi -> Chờ duyệt. */
    @Transactional
    public Map<String, Object> canBoSua(Long id, Map<String, Object> body, String tenDangNhap, boolean gui) {
        ThongBao tb = cuaToi(id, tenDangNhap);
        String tt = trangThaiChuan(tb);
        if (!Set.of(HangSo.TB_NHAP, HangSo.CHO_DUYET, HangSo.TU_CHOI).contains(tt)) {
            throw new LoiNghiepVu("Thông báo \"" + tt + "\" không thể chỉnh sửa");
        }
        ganVaKiemTra(tb, body);
        if (gui || HangSo.CHO_DUYET.equals(tt)) {
            tb.setTrangThai(HangSo.CHO_DUYET);
            tb.setLyDoTuChoi(null);
            tb.setNgayGui(LocalDate.now());
        }
        return sangMap(repo.save(tb));
    }

    @Transactional
    public void canBoXoa(Long id, String tenDangNhap) {
        ThongBao tb = cuaToi(id, tenDangNhap);
        String tt = trangThaiChuan(tb);
        if (!HangSo.TB_NHAP.equals(tt) && !HangSo.TU_CHOI.equals(tt)) {
            throw new LoiNghiepVu("Chỉ xóa được thông báo đang Nháp hoặc bị Từ chối");
        }
        repo.delete(tb);
    }

    private ThongBao cuaToi(Long id, String tenDangNhap) {
        ThongBao tb = layTheoId(id);
        if (!tenDangNhap.equals(tb.getNguoiTao())) {
            throw new LoiNghiepVu(403, "Bạn chỉ được thao tác thông báo do mình tạo");
        }
        return tb;
    }

    public Map<String, Object> chiTiet(Long id) {
        return sangMap(layTheoId(id));
    }

    /** guiNgay = true: Cán bộ gửi thẳng -> "Đã đăng" luôn, sinh viên thấy ngay (Admin vẫn gỡ được). */
    @Transactional
    public Map<String, Object> taoMoi(Map<String, Object> body, String nguoiTao, boolean guiNgay) {
        ThongBao tb = new ThongBao();
        ganVaKiemTra(tb, body);
        tb.setMaThongBao(sinhMa());
        // Thông báo do Admin soạn không cần tự duyệt: vào thẳng "Đã duyệt", Admin bấm Đăng là sinh viên nhận.
        // (Thông báo của Cán bộ vẫn qua canBoTao -> "Chờ duyệt" để Admin kiểm duyệt.)
        tb.setTrangThai(guiNgay ? HangSo.TB_DA_DANG : HangSo.DA_DUYET);
        if (guiNgay) tb.setNgayDang(LocalDateTime.now());
        tb.setNgayGui(LocalDate.now());
        tb.setNguoiTao(DuLieu.rong(nguoiTao) ? "admin" : nguoiTao);
        return sangMap(repo.save(tb));
    }

    @Transactional
    public Map<String, Object> capNhat(Long id, Map<String, Object> body) {
        ThongBao tb = layTheoId(id);
        if (HangSo.TB_DA_GO.equals(trangThaiChuan(tb))) {
            throw new LoiNghiepVu("Thông báo đã gỡ, không thể chỉnh sửa");
        }
        ganVaKiemTra(tb, body);
        // Thông báo bị từ chối, sửa xong sẽ quay lại hàng chờ duyệt
        if (HangSo.TU_CHOI.equals(trangThaiChuan(tb))) {
            tb.setTrangThai(HangSo.CHO_DUYET);
            tb.setLyDoTuChoi(null);
        }
        return sangMap(repo.save(tb));
    }

    @Transactional
    public void duyet(Long id) {
        ThongBao tb = layVaKiemTra(id, HangSo.CHO_DUYET, "Chỉ duyệt được thông báo đang chờ duyệt");
        com.eventmanager.backend.security.PhamVi.chanTuDuyet(tb.getNguoiTao(), "thông báo");
        tb.setTrangThai(HangSo.DA_DUYET);
        repo.save(tb);
    }

    @Transactional
    public void tuChoi(Long id, String lyDo) {
        if (DuLieu.rong(lyDo)) throw new LoiNghiepVu("Vui lòng nhập lý do từ chối");
        ThongBao tb = layVaKiemTra(id, HangSo.CHO_DUYET, "Chỉ từ chối được thông báo đang chờ duyệt");
        com.eventmanager.backend.security.PhamVi.chanTuDuyet(tb.getNguoiTao(), "thông báo");
        tb.setTrangThai(HangSo.TU_CHOI);
        tb.setLyDoTuChoi(lyDo.trim());
        repo.save(tb);
    }

    @Transactional
    public void dang(Long id) {
        ThongBao tb = layVaKiemTra(id, HangSo.DA_DUYET, "Chỉ đăng được thông báo đã duyệt");
        tb.setTrangThai(HangSo.TB_DA_DANG);
        tb.setNgayDang(LocalDateTime.now());
        repo.save(tb);
    }

    @Transactional
    public void go(Long id) {
        ThongBao tb = layVaKiemTra(id, HangSo.TB_DA_DANG, "Chỉ gỡ được thông báo đang đăng");
        tb.setTrangThai(HangSo.TB_DA_GO);
        repo.save(tb);
    }

    // ==================== HÀM PHỤ ====================

    private ThongBao layTheoId(Long id) {
        return repo.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("thông báo"));
    }

    private ThongBao layVaKiemTra(Long id, String trangThaiCan, String loi) {
        ThongBao tb = layTheoId(id);
        if (!trangThaiCan.equals(trangThaiChuan(tb))) throw new LoiNghiepVu(loi);
        return tb;
    }

    private void ganVaKiemTra(ThongBao tb, Map<String, Object> body) {
        String tieuDe = DuLieu.chuoi(body, "tieuDe");
        String noiDung = DuLieu.chuoi(body, "noiDung");
        String doiTuong = DuLieu.chuoi(body, "doiTuong");
        if (tieuDe.isEmpty()) throw new LoiNghiepVu("Tiêu đề không được để trống");
        if (tieuDe.length() > 200) throw new LoiNghiepVu("Tiêu đề tối đa 200 ký tự");
        if (noiDung.isEmpty()) throw new LoiNghiepVu("Nội dung không được để trống");
        if (doiTuong.isEmpty()) throw new LoiNghiepVu("Vui lòng chọn đối tượng nhận");
        if (doiTuong.length() > 255) throw new LoiNghiepVu("Đối tượng nhận tối đa 255 ký tự");
        String nguoiNhan = docNguoiNhan(body.get("nguoiNhan"));
        // Gửi theo nhóm thì chỉ nhận nhóm có tài khoản trong hệ thống (không gửi ra ngoài 3 phân hệ)
        if (nguoiNhan == null && !NHOM_NHAN.contains(doiTuong)) {
            throw new LoiNghiepVu("Đối tượng nhận không hợp lệ: chỉ gửi cho Sinh viên, Cán bộ sự kiện hoặc Tất cả người tham gia");
        }
        tb.setTieuDe(tieuDe);
        tb.setNoiDung(noiDung);
        tb.setDoiTuong(doiTuong);
        tb.setNguoiNhan(nguoiNhan);
    }

    /** Nhóm nhận hợp lệ khi gửi theo nhóm ("Ban tổ chức" là tên cũ của nhóm cán bộ, vẫn giữ). */
    private static final Set<String> NHOM_NHAN =
            Set.of("Tất cả người tham gia", "Tất cả", "Sinh viên", "Cán bộ sự kiện", "Ban tổ chức");

    /** "nguoiNhan": mảng tên đăng nhập (hoặc chuỗi cách nhau dấu phẩy). Kiểm tra từng tài khoản có tồn tại. */
    private String docNguoiNhan(Object giaTri) {
        if (giaTri == null) return null;
        List<String> ds = new ArrayList<>();
        Iterable<?> nguon = giaTri instanceof Collection<?> c ? c : List.of(giaTri.toString().split(","));
        for (Object o : nguon) {
            String ten = o == null ? "" : o.toString().trim();
            if (ten.isEmpty() || ds.contains(ten)) continue;
            if (taiKhoanRepo.findByTenDangNhap(ten).isEmpty()) {
                throw new LoiNghiepVu("Không tìm thấy tài khoản người nhận: " + ten);
            }
            ds.add(ten);
        }
        return ds.isEmpty() ? null : String.join(",", ds);
    }

    private String sinhMa() {
        return DuLieu.maTiepTheo("TB", (int) repo.count() + 1, repo::existsByMaThongBao);
    }

    private Map<String, Object> sangMap(ThongBao tb) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", tb.getId());
        m.put("maThongBao", DuLieu.khongNull(tb.getMaThongBao()));
        m.put("tieuDe", DuLieu.khongNull(tb.getTieuDe()));
        m.put("noiDung", DuLieu.khongNull(tb.getNoiDung()));
        m.put("doiTuong", DuLieu.khongNull(tb.getDoiTuong()));
        m.put("nguoiNhan", dsNguoiNhan(tb));
        m.put("ngayGui", tb.getNgayGui() == null ? "" : tb.getNgayGui().format(DuLieu.NGAY));
        m.put("ngayDang", DuLieu.dinhDang(tb.getNgayDang()));
        m.put("nguoiTao", DuLieu.rong(tb.getNguoiTao()) ? "Cán bộ" : tb.getNguoiTao());
        m.put("trangThai", trangThaiChuan(tb));
        m.put("lyDoTuChoi", DuLieu.khongNull(tb.getLyDoTuChoi()));
        return m;
    }
}
