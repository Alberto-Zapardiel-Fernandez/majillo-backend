package com.majillo.backend.repository;

import com.majillo.backend.entity.SupplierOffer;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de ofertas de proveedores. */
public interface SupplierOfferRepository extends JpaRepository<SupplierOffer, UUID> {
  List<SupplierOffer> findAllByVariantId(UUID variantId);
}
