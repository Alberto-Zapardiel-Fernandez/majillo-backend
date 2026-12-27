package com.majillo.backend.repository;

import com.majillo.backend.entity.Color;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de colores del catálogo. */
public interface ColorRepository extends JpaRepository<Color, UUID> {
  List<Color> findAllByOrderByCodeAsc();
}
