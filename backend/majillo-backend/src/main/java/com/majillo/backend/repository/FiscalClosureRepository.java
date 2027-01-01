package com.majillo.backend.repository;

import com.majillo.backend.entity.FiscalClosure;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de cierres fiscales inmutables. */
public interface FiscalClosureRepository extends JpaRepository<FiscalClosure, UUID> {
  boolean existsByPeriodFromAndPeriodTo(LocalDate from, LocalDate to);
  List<FiscalClosure> findAllByOrderByPeriodFromDesc();
}
