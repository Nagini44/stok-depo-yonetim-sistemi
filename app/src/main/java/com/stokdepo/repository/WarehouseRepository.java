package com.stokdepo.repository;

import com.stokdepo.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Integer> {
    List<Warehouse> findByWarehouseNameContainingIgnoreCaseOrAddressContainingIgnoreCase(String name, String address);
}
