package com.stokdepo.repository;

import com.stokdepo.entity.StockAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockAlertRepository extends JpaRepository<StockAlert, Integer> {
    List<StockAlert> findByIsResolvedFalseOrderByCreatedAtDesc();
    List<StockAlert> findAllByOrderByCreatedAtDesc();
}
