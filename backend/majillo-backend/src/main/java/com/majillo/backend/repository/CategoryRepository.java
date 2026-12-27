package com.majillo.backend.repository;

import com.majillo.backend.entity.Category;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de categorías del catálogo. */
public interface CategoryRepository extends JpaRepository<Category, UUID> {
  List<Category> findAllByOrderByNameAsc();
}
