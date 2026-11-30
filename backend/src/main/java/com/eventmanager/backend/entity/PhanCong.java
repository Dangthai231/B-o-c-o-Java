package com.eventmanager.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * e_PhanCong: phân công cán bộ phụ trách một sự kiện.
 *
 * Tương thích dữ liệu cũ: database cũ của nhóm còn cột {@code ten_dang_nhap_can_bo} (NOT NULL),
 * trong khi code hiện tại dùng cột {@code ten_dang_nhap}. Để không phải sửa cấu trúc database:
 *  - Khi thêm mới: ghi tên cán bộ vào CẢ HAI cột (MySQL không còn từ chối do cột cũ bị trống).
 *  - Khi đọc: nếu cột mới trống (các dòng phân công cũ) thì lấy tên từ cột cũ.
 */
@Entity
@Table(name = "phan_cong",
        uniqueConstraints = @UniqueConstraint(columnNames = {"su_kien_id", "ten_dang_nhap"}))
public class PhanCong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long suKienId;
    @Column(nullable = false)
    private String tenDangNhap;     // tài khoản cán bộ (vai trò CAN_BO)
    @Column(name = "ten_dang_nhap_can_bo")
    private String tenDangNhapCanBo; // cột cũ, chỉ giữ để tương thích database cũ
    private String vaiTroPhuTrach;  // VD: Trưởng ban tổ chức, Hậu cần, Truyền thông
    private LocalDateTime ngayPhanCong;

    /** Trước khi thêm mới: đồng bộ tên cán bộ sang cột cũ. */
    @PrePersist
    void dongBoCotCu() {
        if (tenDangNhapCanBo == null || tenDangNhapCanBo.isBlank()) {
            tenDangNhapCanBo = tenDangNhap;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSuKienId() { return suKienId; }
    public void setSuKienId(Long suKienId) { this.suKienId = suKienId; }

    /** Tên cán bộ: ưu tiên cột mới, dòng cũ (cột mới trống) thì lấy từ cột cũ. */
    public String getTenDangNhap() {
        return (tenDangNhap == null || tenDangNhap.isBlank()) ? tenDangNhapCanBo : tenDangNhap;
    }
    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
        this.tenDangNhapCanBo = tenDangNhap;
    }

    public String getVaiTroPhuTrach() { return vaiTroPhuTrach; }
    public void setVaiTroPhuTrach(String vaiTroPhuTrach) { this.vaiTroPhuTrach = vaiTroPhuTrach; }

    public LocalDateTime getNgayPhanCong() { return ngayPhanCong; }
    public void setNgayPhanCong(LocalDateTime ngayPhanCong) { this.ngayPhanCong = ngayPhanCong; }
}
