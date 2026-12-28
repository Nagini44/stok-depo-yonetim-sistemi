package com.stokdepo.repository;

import com.stokdepo.entity.Stock;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.ArrayList;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Integer>, JpaSpecificationExecutor<Stock> {

    default List<Stock> searchStocks(String keyword, Integer warehouseId) {
        Specification<Stock> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("product").get("productName")), pattern),
                    cb.like(cb.lower(root.get("product").get("barcode")), pattern)
                ));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("warehouse").get("warehouseId"), warehouseId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by("warehouse.warehouseName", "product.productName"));
    }

    @Query("SELECT s FROM Stock s WHERE s.quantity < s.minimumStock ORDER BY s.quantity ASC")
    List<Stock> findLowStockItems();
}
