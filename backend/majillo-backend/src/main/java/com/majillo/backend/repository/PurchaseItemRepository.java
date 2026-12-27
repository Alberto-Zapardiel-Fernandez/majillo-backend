package com.majillo.backend.repository;

import com.majillo.backend.entity.PurchaseItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de líneas de compra. */
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, UUID> {
  List<PurchaseItem> findAllByPurchaseId(UUID id);
}
