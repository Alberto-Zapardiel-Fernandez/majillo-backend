package com.majillo.backend.repository;

import com.majillo.backend.entity.Product;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de productos. */
public interface ProductRepository extends JpaRepository<Product, UUID> {
  List<Product> findAllByOrderByNameAsc();

  boolean existsByCategoryId(UUID categoryId);

  boolean existsByBrandId(UUID brandId);
}
