package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.Brand;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, UUID> {
  List<Brand> findAllByOrderByNameAsc();
}
