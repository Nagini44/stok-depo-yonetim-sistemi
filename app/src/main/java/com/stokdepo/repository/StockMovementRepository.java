package com.stokdepo.repository;

import com.stokdepo.entity.StockMovement;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer>, JpaSpecificationExecutor<StockMovement> {

    default List<StockMovement> searchMovements(
            String keyword,
            Integer warehouseId,
            String movementType,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<StockMovement> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("product").get("productName")), pattern),
                    cb.like(cb.lower(root.get("user").get("firstName")), pattern),
                    cb.like(cb.lower(root.get("user").get("lastName")), pattern)
                ));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("warehouse").get("warehouseId"), warehouseId));
            }
            if (movementType != null && !movementType.isBlank()) {
                predicates.add(cb.equal(root.get("movementType"), movementType));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("movementDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("movementDate"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "movementDate"));
    }
}
