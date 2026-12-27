package com.majillo.backend.repository;

import com.majillo.backend.entity.InventoryMovement;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de movimientos de inventario. */
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
  List<InventoryMovement> findAllByWarehouseIdAndVariantIdOrderByCreatedAtDesc(
      UUID warehouseId, UUID variantId);
}
