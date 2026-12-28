package com.stokdepo.repository;

import com.stokdepo.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Integer> {

    @Query("SELECT s FROM Stock s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(s.product.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(s.product.barcode) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:warehouseId IS NULL OR s.warehouse.warehouseId = :warehouseId) " +
           "ORDER BY s.warehouse.warehouseName, s.product.productName")
    List<Stock> searchStocks(@Param("keyword") String keyword, @Param("warehouseId") Integer warehouseId);

    @Query("SELECT s FROM Stock s WHERE s.quantity < s.minimumStock ORDER BY s.quantity ASC")
    List<Stock> findLowStockItems();
}
