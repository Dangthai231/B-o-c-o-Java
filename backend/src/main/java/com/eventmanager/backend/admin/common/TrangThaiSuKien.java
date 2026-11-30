package com.eventmanager.backend.admin.common;

import com.eventmanager.backend.entity.SuKien;

import java.time.LocalDateTime;

/**
 * Một chỗ duy nhất để đọc trạng thái của sự kiện (dùng chung cho controller và service).
 */
public final class TrangThaiSuKien {

    private TrangThaiSuKien() {
    }

    /**
     * Trạng thái diễn ra tính theo giờ hiện tại (giá trị lưu trong DB không tự đổi theo thời gian).
     * Sự kiện "Đã hủy" giữ nguyên.
     */
    public static String hienTai(SuKien sk) {
        String tt = sk.getTrangThai();
        if (!HangSo.SK_SAP_DIEN_RA.equals(tt) && !HangSo.SK_DANG_DIEN_RA.equals(tt)) return tt;
        LocalDateTime now = LocalDateTime.now();
        if (sk.getThoiGianKetThuc() != null && now.isAfter(sk.getThoiGianKetThuc())) return HangSo.SK_DA_KET_THUC;
        if (sk.getThoiGianBatDau() != null && now.isAfter(sk.getThoiGianBatDau())) return HangSo.SK_DANG_DIEN_RA;
        return HangSo.SK_SAP_DIEN_RA;
    }

    /** Trạng thái duyệt kế hoạch. NULL / rỗng = sự kiện cũ (trước khi có bước duyệt) -> coi là "Đã duyệt". */
    public static String duyet(SuKien sk) {
        return DuLieu.rong(sk.getTrangThaiDuyet()) ? HangSo.DA_DUYET : sk.getTrangThaiDuyet();
    }

    /** Chỉ sự kiện đã duyệt mới được công bố, phân công, giao việc, tải tài liệu. */
    public static boolean daDuyet(SuKien sk) {
        return HangSo.DA_DUYET.equals(duyet(sk));
    }
}
