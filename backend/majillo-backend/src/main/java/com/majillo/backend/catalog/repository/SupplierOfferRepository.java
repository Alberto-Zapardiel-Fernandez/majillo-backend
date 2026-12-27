package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.SupplierOffer;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierOfferRepository extends JpaRepository<SupplierOffer, UUID> {
  List<SupplierOffer> findAllByVariantId(UUID variantId);
}
