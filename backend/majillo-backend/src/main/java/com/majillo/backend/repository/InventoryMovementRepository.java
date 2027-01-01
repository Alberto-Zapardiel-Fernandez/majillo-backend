package com.majillo.backend.repository;

import com.majillo.backend.entity.InventoryMovement;
import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de movimientos de inventario. */
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
  List<InventoryMovement> findAllByWarehouseIdAndVariantIdOrderByCreatedAtDesc(
      UUID warehouseId, UUID variantId);

  @Query("""
      select avg(m.unitCost) from InventoryMovement m
      where m.warehouse.id = :warehouseId and m.variant.id = :variantId
      and m.quantityDelta > 0 and m.unitCost is not null
      """)
  BigDecimal averageInboundCost(UUID warehouseId, UUID variantId);

  List<InventoryMovement> findAllByReasonAndCreatedAtBetween(
      String reason, java.time.Instant from, java.time.Instant to);
}
