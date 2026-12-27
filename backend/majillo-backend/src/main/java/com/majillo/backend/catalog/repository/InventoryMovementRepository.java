package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.InventoryMovement;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
  List<InventoryMovement> findAllByWarehouseIdAndVariantIdOrderByCreatedAtDesc(
      UUID warehouseId, UUID variantId);
}
