package com.majillo.backend.repository;

import com.majillo.backend.entity.InvoiceSeries;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Repositorio de series de facturación. */
public interface InvoiceSeriesRepository extends JpaRepository<InvoiceSeries, UUID> {
  java.util.List<InvoiceSeries> findAllByOrderByCodeAsc();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from InvoiceSeries s where s.id = :id")
  java.util.Optional<InvoiceSeries> findByIdForUpdate(UUID id);
}
