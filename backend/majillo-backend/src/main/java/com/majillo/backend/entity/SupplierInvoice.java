package com.majillo.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Snapshot inmutable de una factura recibida de un proveedor. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "supplier_invoices")
public class SupplierInvoice {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  Supplier supplier;

  @ManyToOne
  @JoinColumn(name = "purchase_id")
  Purchase purchase;

  @Column(name = "supplier_invoice_number", nullable = false, length = 100)
  String supplierInvoiceNumber;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  SupplierInvoiceStatus status = SupplierInvoiceStatus.DRAFT;

  @Column(name = "document_type", nullable = false, length = 30)
  String documentType = "INVOICE";

  @ManyToOne
  @JoinColumn(name = "rectified_invoice_id")
  SupplierInvoice rectifiedInvoice;

  @Column(name = "rectification_reason", length = 500)
  String rectificationReason;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_status", nullable = false, length = 30)
  SupplierInvoicePaymentStatus paymentStatus = SupplierInvoicePaymentStatus.UNPAID;

  @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
  BigDecimal paidAmount = BigDecimal.ZERO;

  @Column(name = "paid_at")
  Instant paidAt;

  @Column(name = "issue_date", nullable = false)
  LocalDate issueDate;

  LocalDate operationDate;
  LocalDate dueDate;

  @Column(name = "currency_code", nullable = false, length = 3)
  String currencyCode = "EUR";

  @Column(name = "supplier_legal_name", nullable = false, length = 200)
  String supplierLegalName;

  @Column(name = "supplier_tax_identifier", length = 30)
  String supplierTaxIdentifier;

  @Column(name = "supplier_address", columnDefinition = "TEXT")
  String supplierAddress;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal subtotal = BigDecimal.ZERO;

  @Column(name = "discount_total", nullable = false, precision = 12, scale = 2)
  BigDecimal discountTotal = BigDecimal.ZERO;

  @Column(name = "tax_total", nullable = false, precision = 12, scale = 2)
  BigDecimal taxTotal = BigDecimal.ZERO;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal total = BigDecimal.ZERO;

  @Column(columnDefinition = "TEXT")
  String notes;

  @Column(name = "recorded_at", nullable = false)
  Instant recordedAt = Instant.now();

  @OneToMany(mappedBy = "supplierInvoice", cascade = CascadeType.ALL, orphanRemoval = true)
  List<SupplierInvoiceItem> items = new ArrayList<>();

  public SupplierInvoice(
      Supplier supplier,
      Purchase purchase,
      String invoiceNumber,
      LocalDate issueDate,
      LocalDate operationDate,
      LocalDate dueDate,
      String currencyCode,
      String notes) {
    this.supplier = supplier;
    this.purchase = purchase;
    this.supplierInvoiceNumber = invoiceNumber;
    this.issueDate = issueDate;
    this.operationDate = operationDate;
    this.dueDate = dueDate;
    this.currencyCode = currencyCode;
    this.notes = notes;
    this.supplierLegalName = supplier.getName();
    this.supplierTaxIdentifier = supplier.getTaxIdentifier();
  }

  public void addItem(SupplierInvoiceItem item) {
    if (status != SupplierInvoiceStatus.DRAFT)
      throw new IllegalStateException("La factura recibida no es editable");
    items.add(item);
    subtotal = subtotal.add(item.getTaxableBase());
    BigDecimal signedDiscount =
        item.getSign() == 1 ? item.getDiscount() : item.getDiscount().negate();
    discountTotal = discountTotal.add(signedDiscount);
    taxTotal = taxTotal.add(item.getTaxAmount());
    total = total.add(item.getTotal());
  }

  public void record() {
    if (status != SupplierInvoiceStatus.DRAFT)
      throw new IllegalStateException("La factura recibida no es editable");
    if (items.isEmpty()) throw new IllegalStateException("La factura debe tener líneas");
    status = SupplierInvoiceStatus.RECORDED;
    recordedAt = Instant.now();
  }

  public void markAsCreditNote(SupplierInvoice original, String reason) {
    if (status != SupplierInvoiceStatus.DRAFT)
      throw new IllegalStateException("La factura recibida no es editable");
    if (original == null || original.getStatus() != SupplierInvoiceStatus.RECORDED)
      throw new IllegalArgumentException("Solo se puede rectificar una factura registrada");
    if (reason == null || reason.isBlank())
      throw new IllegalArgumentException("El motivo de rectificación es obligatorio");
    documentType = "CREDIT_NOTE";
    rectifiedInvoice = original;
    rectificationReason = reason.trim();
    supplierLegalName = original.getSupplierLegalName();
    supplierTaxIdentifier = original.getSupplierTaxIdentifier();
    supplierAddress = original.getSupplierAddress();
    currencyCode = original.getCurrencyCode();
  }

  public void registerPayment(BigDecimal amount) {
    if (status != SupplierInvoiceStatus.RECORDED)
      throw new IllegalStateException("Solo se puede pagar una factura registrada");
    if (total.signum() <= 0) throw new IllegalStateException("El documento no tiene saldo a pagar");
    if (amount == null || amount.signum() <= 0)
      throw new IllegalArgumentException("El importe del pago debe ser positivo");
    BigDecimal next = paidAmount.add(amount).setScale(2, java.math.RoundingMode.HALF_UP);
    if (next.compareTo(total) > 0)
      throw new IllegalArgumentException("El pago supera el saldo pendiente");
    paidAmount = next;
    paymentStatus =
        next.compareTo(total) == 0
            ? SupplierInvoicePaymentStatus.PAID
            : SupplierInvoicePaymentStatus.PARTIALLY_PAID;
    if (paymentStatus == SupplierInvoicePaymentStatus.PAID) paidAt = Instant.now();
  }
}
