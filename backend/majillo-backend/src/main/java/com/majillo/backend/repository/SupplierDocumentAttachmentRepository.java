package com.majillo.backend.repository;

import com.majillo.backend.entity.SupplierDocumentAttachment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de justificantes de facturas y pagos de proveedores. */
public interface SupplierDocumentAttachmentRepository
    extends JpaRepository<SupplierDocumentAttachment, UUID> {
  List<SupplierDocumentAttachment> findAllBySupplierInvoiceIdOrderByCreatedAtAsc(UUID invoiceId);
}
