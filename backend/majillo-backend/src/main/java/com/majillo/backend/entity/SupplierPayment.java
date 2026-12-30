package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Pago inmutable asociado a una factura recibida. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "supplier_payments")
public class SupplierPayment {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_invoice_id")
  SupplierInvoice supplierInvoice;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal amount;

  @Column(name = "payment_date", nullable = false)
  LocalDate paymentDate;

  @Column(length = 100)
  String reference;

  @Column(columnDefinition = "TEXT")
  String notes;

  @Column(name = "created_at", nullable = false)
  Instant createdAt = Instant.now();

  @Enumerated(EnumType.STRING)
  @Column(name = "reconciliation_status", nullable = false, length = 30)
  SupplierPaymentReconciliationStatus reconciliationStatus =
      SupplierPaymentReconciliationStatus.UNRECONCILED;

  @Column(name = "bank_transaction_id", length = 150)
  String bankTransactionId;

  @Column(name = "bank_account", length = 100)
  String bankAccount;

  @Column(name = "reconciled_at")
  Instant reconciledAt;

  @Column(name = "reconciliation_notes", columnDefinition = "TEXT")
  String reconciliationNotes;

  public SupplierPayment(
      SupplierInvoice supplierInvoice,
      BigDecimal amount,
      LocalDate paymentDate,
      String reference,
      String notes) {
    if (amount == null || amount.signum() <= 0)
      throw new IllegalArgumentException("El importe del pago debe ser positivo");
    if (paymentDate == null) throw new IllegalArgumentException("La fecha de pago es obligatoria");
    this.supplierInvoice = supplierInvoice;
    this.amount = amount.setScale(2, java.math.RoundingMode.HALF_UP);
    this.paymentDate = paymentDate;
    this.reference = reference;
    this.notes = notes;
  }

  public void reconcile(String bankTransactionId, String bankAccount, String notes) {
    if (bankTransactionId == null || bankTransactionId.isBlank())
      throw new IllegalArgumentException("La referencia bancaria es obligatoria");
    reconciliationStatus = SupplierPaymentReconciliationStatus.RECONCILED;
    this.bankTransactionId = bankTransactionId.trim();
    this.bankAccount = bankAccount == null || bankAccount.isBlank() ? null : bankAccount.trim();
    reconciliationNotes = notes == null || notes.isBlank() ? null : notes.trim();
    reconciledAt = Instant.now();
  }
}
