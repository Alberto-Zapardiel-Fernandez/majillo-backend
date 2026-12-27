package com.majillo.backend.catalog.repository;

import com.majillo.backend.catalog.entity.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SizeRepository extends JpaRepository<Size, UUID> {
  List<Size> findAllByOrderByCodeAsc();
}
