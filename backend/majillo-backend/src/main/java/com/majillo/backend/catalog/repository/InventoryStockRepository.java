package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.InventoryStock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface InventoryStockRepository extends JpaRepository<InventoryStock, UUID> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<InventoryStock> findByWarehouseIdAndVariantId(UUID warehouseId, UUID variantId);
}
