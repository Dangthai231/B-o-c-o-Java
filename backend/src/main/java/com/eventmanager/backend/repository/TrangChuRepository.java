package com.eventmanager.backend.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Số liệu thống kê tính trực tiếp từ dữ liệu nghiệp vụ (không lưu bảng riêng, không có số mặc định):
 * - Sự kiện: bảng su_kien, chỉ sự kiện đã duyệt.
 * - Đăng ký / điểm danh: bảng dang_ky_su_kien (nguồn duy nhất; bảng cũ nguoi_tham_gia không dùng để thống kê).
 * - Công việc: bảng cong_viec.
 * phamVi = null: toàn hệ thống (Admin); ngược lại chỉ các sự kiện được phân công (Cán bộ).
 */
@Repository
public class TrangChuRepository {

    // Khớp TrangThaiSuKien.daDuyet: chỉ "Đã duyệt" (NULL không được tính)
    private static final String DA_DUYET = "s.trang_thai_duyet = 'Đã duyệt'";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private int dem(String sql, Object... thamSo) {
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, gio(thamSo));
        return count != null ? count : 0;
    }

    /**
     * Hibernate lưu thời gian qua java.sql.Timestamp nên driver MySQL đổi sang múi giờ của kết nối (serverTimezone=UTC).
     * Câu SQL tự viết phải truyền thời gian cùng kiểu Timestamp (và lấy "bây giờ" từ Java thay cho CURRENT_TIMESTAMP
     * của MySQL – vốn theo giờ máy) thì mới so sánh đúng, không lệch 7 tiếng.
     */
    private static Object[] gio(Object... thamSo) {
        Object[] kq = thamSo.clone();
        for (int i = 0; i < kq.length; i++) {
            if (kq[i] instanceof LocalDateTime t) kq[i] = java.sql.Timestamp.valueOf(t);
        }
        return kq;
    }

    /** Điều kiện giới hạn sự kiện theo phạm vi (id là số nguyên lấy từ CSDL nên ghép chuỗi an toàn). */
    private static String phamVi(String cot, Set<Long> ids) {
        if (ids == null) return "";
        if (ids.isEmpty()) return " AND 1 = 0";
        return " AND " + cot + " IN (" + ids.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
    }

    public Map<String, Object> getThongKeTongQuan(Set<Long> ids) {
        String sk = "SELECT COUNT(*) FROM su_kien s WHERE " + DA_DUYET + phamVi("s.id", ids);
        String dk = "SELECT COUNT(*) FROM dang_ky_su_kien d JOIN su_kien s ON s.id = d.su_kien_id WHERE "
                + DA_DUYET + " AND s.trang_thai <> 'Đã hủy'" + phamVi("s.id", ids);
        String cv = "SELECT COUNT(*) FROM cong_viec c WHERE 1 = 1" + phamVi("c.su_kien_id", ids);
        String tl = "SELECT COUNT(*) FROM tai_lieu_su_kien t WHERE 1 = 1" + phamVi("t.su_kien_id", ids);

        Map<String, Object> map = new LinkedHashMap<>();
        LocalDateTime bayGio = LocalDateTime.now();
        map.put("soSuKien", dem(sk + " AND s.trang_thai <> 'Đã hủy' AND ? BETWEEN s.thoi_gian_bat_dau AND s.thoi_gian_ket_thuc", bayGio));
        map.put("soSuKienHoanThanh", dem(sk + " AND s.trang_thai <> 'Đã hủy' AND s.thoi_gian_ket_thuc < ?", bayGio));
        map.put("soNguoiThamGia", dem(dk + " AND d.trang_thai <> 'Đã hủy'"));
        map.put("soDaThamGia", dem(dk + " AND d.trang_thai = 'Đã tham gia'"));
        map.put("soCongViec", dem(cv));
        map.put("soCongViecHoanThanh", dem(cv + " AND c.trang_thai = 'Hoàn thành'"));
        map.put("soCongViecQuaHan", dem(cv + " AND c.han_chot < CURRENT_DATE AND (c.trang_thai IS NULL OR c.trang_thai <> 'Hoàn thành')"));
        map.put("soTaiLieu", dem(tl));
        map.put("soThongBao", dem("SELECT COUNT(*) FROM thong_bao WHERE trang_thai = 'Đã đăng'"));
        return map;
    }

    // Báo cáo theo khoảng ngày bắt đầu sự kiện (tuNgay / denNgay có thể null)
    public Map<String, Object> getThongKeBaoCao(LocalDate tuNgay, LocalDate denNgay, Set<Long> ids) {
        Map<String, Object> map = new HashMap<>();
        LocalDateTime tu = tuNgay != null ? tuNgay.atStartOfDay() : LocalDateTime.of(1900, 1, 1, 0, 0);
        LocalDateTime den = denNgay != null ? denNgay.plusDays(1).atStartOfDay().minusSeconds(1)
                : LocalDateTime.of(2999, 12, 31, 23, 59);
        // Biểu đồ 12 tháng: chỉ theo khoảng ngày khi lọc đủ 2 đầu (controller giới hạn tối đa 12 tháng),
        // còn lại lấy năm nay -> không bao giờ cộng dồn cùng một tháng của các năm khác nhau.
        boolean locDuHaiDau = tuNgay != null && denNgay != null;

        String daDuyet = DA_DUYET + " AND s.thoi_gian_bat_dau BETWEEN ? AND ?" + phamVi("s.id", ids);
        String conHieuLuc = daDuyet + " AND s.trang_thai <> 'Đã hủy'";

        int tongSuKien = dem("SELECT COUNT(*) FROM su_kien s WHERE " + daDuyet, tu, den);
        int dangDienRa = dem("SELECT COUNT(*) FROM su_kien s WHERE " + conHieuLuc
                + " AND ? BETWEEN s.thoi_gian_bat_dau AND s.thoi_gian_ket_thuc", tu, den, LocalDateTime.now());
        int hoanThanh = dem("SELECT COUNT(*) FROM su_kien s WHERE " + conHieuLuc + " AND s.thoi_gian_ket_thuc < ?", tu, den, LocalDateTime.now());
        int daHuy = dem("SELECT COUNT(*) FROM su_kien s WHERE " + daDuyet + " AND s.trang_thai = 'Đã hủy'", tu, den);

        // Lượt đăng ký còn hiệu lực (không tính sự kiện đã hủy) và số lượt "Đã tham gia"
        String dangKy = "SELECT COUNT(*) FROM dang_ky_su_kien d JOIN su_kien s ON s.id = d.su_kien_id WHERE " + conHieuLuc;
        int tongThamGia = dem(dangKy + " AND d.trang_thai <> 'Đã hủy'", tu, den);
        int daThamDu = dem(dangKy + " AND d.trang_thai = 'Đã tham gia'", tu, den);
        int vangMat = dem(dangKy + " AND d.trang_thai = 'Vắng mặt'", tu, den);
        int tyLe = tongThamGia > 0 ? (int) Math.round((double) daThamDu * 100 / tongThamGia) : 0;

        // Số sự kiện theo tháng: có lọc thì theo khoảng ngày đã chọn, không lọc thì trong năm nay
        final int[] monthly = new int[12];
        jdbcTemplate.query("SELECT MONTH(s.thoi_gian_bat_dau) AS thang, COUNT(*) AS sl FROM su_kien s WHERE " + daDuyet
                + (locDuHaiDau ? "" : " AND YEAR(s.thoi_gian_bat_dau) = YEAR(CURRENT_DATE)")
                + " GROUP BY MONTH(s.thoi_gian_bat_dau)", rs -> {
            int thang = rs.getInt("thang");
            if (thang >= 1 && thang <= 12) {
                monthly[thang - 1] += rs.getInt("sl");
            }
        }, gio(tu, den));

        map.put("tongSuKien", tongSuKien);
        map.put("dangDienRa", dangDienRa);
        map.put("hoanThanh", hoanThanh);
        map.put("daHuy", daHuy);
        map.put("tongThamGia", tongThamGia);
        map.put("daThamDu", daThamDu);
        map.put("vangMat", vangMat);
        map.put("tyLeThamDu", tyLe + "%");
        map.put("monthlyEvents", monthly);
        return map;
    }
}
