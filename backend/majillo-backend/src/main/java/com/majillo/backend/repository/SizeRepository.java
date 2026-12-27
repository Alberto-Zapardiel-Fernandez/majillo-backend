package com.majillo.backend.repository;

import com.majillo.backend.entity.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de tallas del catálogo. */
public interface SizeRepository extends JpaRepository<Size, UUID> {
  List<Size> findAllByOrderByCodeAsc();
}
