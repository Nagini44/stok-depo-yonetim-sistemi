package com.stokdepo.repository;

import com.stokdepo.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {

    @Query("SELECT m FROM StockMovement m WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(m.product.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(m.user.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(m.user.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:warehouseId IS NULL OR m.warehouse.warehouseId = :warehouseId) " +
           "AND (:movementType IS NULL OR :movementType = '' OR m.movementType = :movementType) " +
           "AND (:startDate IS NULL OR m.movementDate >= :startDate) " +
           "AND (:endDate IS NULL OR m.movementDate <= :endDate) " +
           "ORDER BY m.movementDate DESC")
    List<StockMovement> searchMovements(
            @Param("keyword") String keyword,
            @Param("warehouseId") Integer warehouseId,
            @Param("movementType") String movementType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
