package com.majillo.backend.controller;

import com.majillo.backend.api.dto.SupplierInvoiceRequest;
import com.majillo.backend.api.dto.SupplierPaymentRequest;
import com.majillo.backend.api.dto.SupplierRectificationRequest;
import com.majillo.backend.api.dto.PaymentReconciliationRequest;
import com.majillo.backend.service.SupplierDocumentService;
import com.majillo.backend.api.generated.SupplierInvoicesApi;
import com.majillo.backend.service.CommerceService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

/** API REST para registrar y consultar facturas recibidas de proveedores. */
@RestController
@RequestMapping("/api/v1")
public class SupplierInvoiceController implements SupplierInvoicesApi {
  private final CommerceService service;
  private final SupplierDocumentService documents;

  public SupplierInvoiceController(CommerceService service, SupplierDocumentService documents) {
    this.service = service;
    this.documents = documents;
  }

  @GetMapping("/supplier-invoices")
  @Override
  public ResponseEntity<Object> listSupplierInvoices() {
    return ResponseEntity.ok(service.supplierInvoices());
  }

  @PostMapping("/supplier-invoices")
  @Override
  public ResponseEntity<Object> createSupplierInvoice(
      @Valid @RequestBody SupplierInvoiceRequest request) {
    return ResponseEntity.status(201)
        .body(
            service.createSupplierInvoice(
                request.getSupplierId(),
                request.getPurchaseId(),
                request.getInvoiceNumber(),
                request.getIssueDate(),
                request.getOperationDate(),
                request.getDueDate(),
                request.getCurrencyCode(),
                request.getNotes(),
                request.getLines()));
  }

  @PostMapping("/supplier-invoices/{id}/rectify")
  @Override
  public ResponseEntity<Object> rectifySupplierInvoice(
      @PathVariable UUID id, @Valid @RequestBody SupplierRectificationRequest request) {
    return ResponseEntity.status(201)
        .body(
            service.rectifySupplierInvoice(
                id,
                request.getInvoiceNumber(),
                request.getIssueDate(),
                request.getReason(),
                request.getLines()));
  }

  @GetMapping("/supplier-invoices/{id}/payments")
  @Override
  public ResponseEntity<Object> listSupplierInvoicePayments(@PathVariable UUID id) {
    return ResponseEntity.ok(service.supplierInvoicePayments(id));
  }

  @PostMapping("/supplier-invoices/{id}/payments")
  @Override
  public ResponseEntity<Object> registerSupplierInvoicePayment(
      @PathVariable UUID id, @Valid @RequestBody SupplierPaymentRequest request) {
    return ResponseEntity.status(201)
        .body(
            service.registerSupplierInvoicePayment(
                id,
                request.getAmount(),
                request.getPaymentDate(),
                request.getReference(),
                request.getNotes()));
  }

  @PostMapping("/supplier-payments/{id}/reconcile")
  @Override
  public ResponseEntity<Object> reconcileSupplierPayment(
      @PathVariable UUID id, @Valid @RequestBody PaymentReconciliationRequest request) {
    return ResponseEntity.ok(
        service.reconcileSupplierPayment(
            id, request.getBankTransactionId(), request.getBankAccount(), request.getNotes()));
  }

  @GetMapping("/supplier-invoices/{id}/attachments")
  @Override
  public ResponseEntity<Object> listSupplierInvoiceAttachments(@PathVariable UUID id) {
    return ResponseEntity.ok(documents.list(id));
  }

  @PostMapping("/supplier-invoices/{id}/attachments")
  @Override
  public ResponseEntity<Object> uploadSupplierInvoiceAttachment(
      @PathVariable UUID id,
      @RequestPart("file") MultipartFile file,
      @RequestPart("documentType") String documentType,
      @RequestPart(value = "paymentId", required = false) UUID paymentId) {
    return ResponseEntity.status(201)
        .body(documents.upload(id, paymentId, documentType, file));
  }

  @GetMapping("/supplier-invoices/{id}/attachments/{attachmentId}/download")
  public ResponseEntity<Object> downloadSupplierInvoiceAttachment(
      @PathVariable UUID id, @PathVariable UUID attachmentId) {
    return ResponseEntity.ok(documents.signedDownloadUrl(id, attachmentId));
  }
}
