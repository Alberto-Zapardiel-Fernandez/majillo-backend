package com.majillo.backend.repository;

import com.majillo.backend.entity.ProductVariant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de variantes de producto. */
public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {
  List<ProductVariant> findAllByProductId(UUID productId);

  boolean existsBySizeId(UUID sizeId);

  boolean existsByColorId(UUID colorId);
}
