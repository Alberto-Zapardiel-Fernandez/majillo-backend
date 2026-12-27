package com.majillo.backend.repository;

import com.majillo.backend.entity.InvoiceSeries;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de series de facturación. */
public interface InvoiceSeriesRepository extends JpaRepository<InvoiceSeries, UUID> {}
