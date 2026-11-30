package com.eventmanager.backend.repository;

import com.eventmanager.backend.entity.TaiLieuSuKien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaiLieuRepository extends JpaRepository<TaiLieuSuKien, Long> {
    java.util.List<TaiLieuSuKien> findAllByOrderByIdDesc();
}