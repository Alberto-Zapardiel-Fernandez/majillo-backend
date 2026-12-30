package com.majillo.backend.repository;

import com.majillo.backend.entity.SupplierPayment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de pagos de facturas recibidas. */
public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, UUID> {
  List<SupplierPayment> findAllBySupplierInvoiceId(UUID supplierInvoiceId);
}
