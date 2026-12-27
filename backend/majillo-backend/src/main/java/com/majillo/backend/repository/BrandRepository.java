package com.majillo.backend.repository;

import com.majillo.backend.entity.Brand;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de marcas del catálogo. */
public interface BrandRepository extends JpaRepository<Brand, UUID> {
  List<Brand> findAllByOrderByNameAsc();
}
