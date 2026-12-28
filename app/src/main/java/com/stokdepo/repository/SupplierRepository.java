package com.stokdepo.repository;

import com.stokdepo.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    List<Supplier> findBySupplierNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
}
