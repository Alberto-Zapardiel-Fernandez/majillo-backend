package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.Product;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
  List<Product> findAllByOrderByNameAsc();
}
