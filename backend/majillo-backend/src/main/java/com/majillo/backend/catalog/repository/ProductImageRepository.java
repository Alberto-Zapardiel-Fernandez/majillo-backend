package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.ProductImage;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a los metadatos de imágenes de producto. */
public interface ProductImageRepository extends JpaRepository<ProductImage, UUID> {

  List<ProductImage> findAllByProductIdOrderBySortOrderAscCreatedAtAsc(UUID productId);

  List<ProductImage> findAllByProductIdOrderBySortOrderAsc(UUID productId);
}
