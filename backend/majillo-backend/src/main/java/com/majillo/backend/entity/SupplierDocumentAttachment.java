package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Metadatos de un justificante almacenado de forma privada. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "supplier_document_attachments")
public class SupplierDocumentAttachment {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_invoice_id")
  SupplierInvoice supplierInvoice;

  @ManyToOne
  @JoinColumn(name = "supplier_payment_id")
  SupplierPayment supplierPayment;

  @Column(name = "document_type", nullable = false, length = 40)
  String documentType;

  @Column(name = "original_filename", nullable = false, length = 255)
  String originalFilename;

  @Column(name = "storage_path", nullable = false, unique = true, length = 500)
  String storagePath;

  @Column(name = "mime_type", nullable = false, length = 100)
  String mimeType;

  @Column(name = "file_size", nullable = false)
  long fileSize;

  @Column(nullable = false, length = 64)
  String sha256;

  @Column(name = "created_at", nullable = false)
  Instant createdAt = Instant.now();

  public SupplierDocumentAttachment(
      SupplierInvoice invoice,
      SupplierPayment payment,
      String documentType,
      String originalFilename,
      String storagePath,
      String mimeType,
      long fileSize,
      String sha256) {
    this.supplierInvoice = invoice;
    this.supplierPayment = payment;
    this.documentType = documentType;
    this.originalFilename = originalFilename;
    this.storagePath = storagePath;
    this.mimeType = mimeType;
    this.fileSize = fileSize;
    this.sha256 = sha256;
  }
}
