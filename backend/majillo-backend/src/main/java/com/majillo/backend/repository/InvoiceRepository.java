package com.majillo.backend.repository;

import com.majillo.backend.entity.Invoice;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de facturas. */
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {}
