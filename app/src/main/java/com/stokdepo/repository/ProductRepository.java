package com.stokdepo.repository;

import com.stokdepo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(p.barcode) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR p.category.categoryId = :categoryId) " +
           "ORDER BY p.productId DESC")
    List<Product> searchProducts(@Param("keyword") String keyword, @Param("categoryId") Integer categoryId);
}
