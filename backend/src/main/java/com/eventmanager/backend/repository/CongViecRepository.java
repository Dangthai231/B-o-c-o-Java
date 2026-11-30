package com.eventmanager.backend.repository;

import com.eventmanager.backend.entity.CongViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CongViecRepository extends JpaRepository<CongViec, Long> {

    List<CongViec> findAllByOrderByIdDesc();

    List<CongViec> findBySuKienIdOrderByIdDesc(Long suKienId);
}
