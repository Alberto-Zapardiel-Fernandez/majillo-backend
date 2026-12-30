package com.majillo.backend.repository;

import com.majillo.backend.entity.Invoice;
import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de facturas. */
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
  /** Obtiene todas las facturas con sus líneas disponibles para serialización. */
  @EntityGraph(attributePaths = "items")
  List<Invoice> findAllByOrderByIssuedAtDesc();

  List<Invoice> findAllByRectifiedInvoiceId(UUID invoiceId);
}
