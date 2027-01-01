package com.majillo.backend.repository;

import com.majillo.backend.entity.Invoice;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio de facturas. */
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
  /** Obtiene todas las facturas con sus líneas disponibles para serialización. */
  @EntityGraph(attributePaths = {"items", "series", "rectifiedInvoice"})
  List<Invoice> findAllByOrderByIssuedAtDesc();

  /** Obtiene una factura con los datos necesarios para generar su PDF. */
  @EntityGraph(attributePaths = {"items", "series", "rectifiedInvoice"})
  Optional<Invoice> findForPdfById(UUID id);

  /** Obtiene una factura preparada para serializar su detalle fiscal. */
  @EntityGraph(attributePaths = {"items", "series"})
  @Query("select i from Invoice i where i.id = :invoiceId")
  java.util.Optional<Invoice> findByIdWithItemsAndSeries(@Param("invoiceId") UUID invoiceId);

  /** Obtiene las rectificativas enlazadas con una factura original. */
  @Query("select i from Invoice i where i.rectifiedInvoice.id = :invoiceId")
  List<Invoice> findAllByRectifiedInvoiceId(@Param("invoiceId") UUID invoiceId);
}
