package com.majillo.backend.repository;

import com.majillo.backend.entity.Warehouse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de almacenes. */
public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
  List<Warehouse> findAllByOrderByNameAsc();

  boolean existsByCodeIgnoreCase(String code);

  boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);
}
