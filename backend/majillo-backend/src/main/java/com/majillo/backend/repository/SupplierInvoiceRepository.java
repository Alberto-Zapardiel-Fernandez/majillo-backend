package com.majillo.backend.repository;

import com.majillo.backend.entity.SupplierInvoice;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de facturas recibidas de proveedores. */
public interface SupplierInvoiceRepository extends JpaRepository<SupplierInvoice, UUID> {
  List<SupplierInvoice> findAllBySupplierId(UUID supplierId);

  List<SupplierInvoice> findAllByRectifiedInvoiceId(UUID invoiceId);

  boolean existsBySupplierIdAndSupplierInvoiceNumber(UUID supplierId, String invoiceNumber);
}
