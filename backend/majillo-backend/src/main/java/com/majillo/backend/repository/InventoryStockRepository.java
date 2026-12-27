package com.majillo.backend.repository;

import com.majillo.backend.entity.InventoryStock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Repositorio de existencias por almacén y variante. */
public interface InventoryStockRepository extends JpaRepository<InventoryStock, UUID> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<InventoryStock> findByWarehouseIdAndVariantId(UUID warehouseId, UUID variantId);
}
