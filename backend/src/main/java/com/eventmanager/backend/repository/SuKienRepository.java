package com.eventmanager.backend.repository;

import com.eventmanager.backend.entity.SuKien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SuKienRepository extends JpaRepository<SuKien, Long> {
    // Tìm theo tên (chứa từ khóa) và thời gian bắt đầu nằm trong khoảng [tu, den]
    // Spring Data tự sinh câu SQL từ tên hàm
    List<SuKien> findByTenSuKienContainingIgnoreCaseAndThoiGianBatDauBetweenOrderByThoiGianBatDauAsc(
            String tuKhoa, LocalDateTime tu, LocalDateTime den);

    Optional<SuKien> findByMaSuKien(String maSuKien);

    /** Khóa dòng sự kiện (SELECT ... FOR UPDATE) trong transaction đăng ký để không vượt số lượng khi đăng ký đồng thời. */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT s FROM SuKien s WHERE s.id = :id")
    Optional<SuKien> khoaTheoId(@org.springframework.data.repository.query.Param("id") Long id);
}
