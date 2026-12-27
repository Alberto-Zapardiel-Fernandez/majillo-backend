package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.Warehouse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
  List<Warehouse> findAllByOrderByNameAsc();
}
