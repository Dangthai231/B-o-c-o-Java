package com.eventmanager.backend.repository;

import com.eventmanager.backend.entity.PhanCong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Các truy vấn theo tên cán bộ xét cả cột mới (ten_dang_nhap) lẫn cột cũ (ten_dang_nhap_can_bo)
 * để các dòng phân công cũ (cột mới trống) vẫn được nhận ra.
 */
@Repository
public interface PhanCongRepository extends JpaRepository<PhanCong, Long> {
    String THEO_CAN_BO = "(p.tenDangNhap = :ten"
            + " or ((p.tenDangNhap is null or p.tenDangNhap = '') and p.tenDangNhapCanBo = :ten))";

    List<PhanCong> findBySuKienIdOrderByNgayPhanCongAsc(Long suKienId);

    @Query("select count(p) > 0 from PhanCong p where p.suKienId = :suKienId and " + THEO_CAN_BO)
    boolean existsBySuKienIdAndTenDangNhap(@Param("suKienId") Long suKienId, @Param("ten") String tenDangNhap);

    long countBySuKienId(Long suKienId);

    @Query("select p from PhanCong p where " + THEO_CAN_BO)
    List<PhanCong> findByTenDangNhap(@Param("ten") String tenDangNhap);

    @Modifying
    @Query("delete from PhanCong p where " + THEO_CAN_BO)
    void deleteByTenDangNhap(@Param("ten") String tenDangNhap);
}
