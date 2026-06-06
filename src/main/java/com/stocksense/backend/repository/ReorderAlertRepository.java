package com.stocksense.backend.repository;

import com.stocksense.backend.entity.ReorderAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReorderAlertRepository extends JpaRepository<ReorderAlert, Long> {

    List<ReorderAlert> findByStatusOrderByCreatedAtDesc(String status);

    List<ReorderAlert> findAllByOrderByCreatedAtDesc();

    List<ReorderAlert> findByProductIdAndStatus(Long productId, String status);
}
