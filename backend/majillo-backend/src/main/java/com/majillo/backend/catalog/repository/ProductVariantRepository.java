package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.ProductVariant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {
  List<ProductVariant> findAllByProductId(UUID productId);
}
