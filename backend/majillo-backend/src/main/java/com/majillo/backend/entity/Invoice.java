package com.majillo.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Factura emitida a partir de un pedido. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "series_id")
  @JsonIgnore
  InvoiceSeries series;

  @Column(nullable = false)
  long number;

  @ManyToOne
  @JoinColumn(name = "order_id")
  @JsonIgnore
  Order order;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  InvoiceStatus status = InvoiceStatus.DRAFT;

  Instant issuedAt;

  @Column(nullable = false, length = 30)
  String documentType = "INVOICE";

  LocalDate operationDate;

  @Column(name = "currency_code", nullable = false, length = 3)
  String currencyCode = "EUR";

  @Column(name = "issuer_legal_name", length = 200)
  String issuerLegalName;

  @Column(name = "issuer_tax_identifier", length = 30)
  String issuerTaxIdentifier;

  @Column(name = "issuer_address", columnDefinition = "TEXT")
  String issuerAddress;

  @Column(name = "recipient_name", length = 200)
  String recipientName;

  @Column(name = "recipient_company_name", length = 200)
  String recipientCompanyName;

  @Column(name = "recipient_tax_identifier", length = 30)
  String recipientTaxIdentifier;

  @Column(name = "recipient_address", columnDefinition = "TEXT")
  String recipientAddress;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal subtotal = BigDecimal.ZERO;

  @Column(name = "discount_total", nullable = false, precision = 12, scale = 2)
  BigDecimal discountTotal = BigDecimal.ZERO;

  @Column(name = "tax_total", nullable = false, precision = 12, scale = 2)
  BigDecimal taxTotal = BigDecimal.ZERO;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal total = BigDecimal.ZERO;

  @Column(name = "fiscal_territory", nullable = false, length = 30)
  String fiscalTerritory = "SPAIN_MAINLAND";

  @ManyToOne
  @JoinColumn(name = "rectified_invoice_id")
  @JsonIgnore
  Invoice rectifiedInvoice;

  /** Identificador de la factura original cuando este documento es rectificativo. */
  @JsonProperty("rectifiedInvoiceId")
  public UUID getRectifiedInvoiceId() {
    return rectifiedInvoice == null ? null : rectifiedInvoice.getId();
  }

  @Column(name = "rectification_reason", length = 500)
  String rectificationReason;

  @Column(name = "rectification_mode", length = 30)
  String rectificationMode;

  @Column(name = "rectification_reference", length = 100)
  String rectificationReference;

  @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
  List<InvoiceItem> items = new ArrayList<>();

  public Invoice(InvoiceSeries s, Order o) {
    series = s;
    order = o;
    number = s.allocate();
  }

  /** Código de la serie fiscal que, junto al número, identifica el documento. */
  @JsonProperty("seriesCode")
  public String getSeriesCode() {
    return series == null ? null : series.getCode();
  }

  public void issue() {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    status = InvoiceStatus.ISSUED;
    issuedAt = Instant.now();
  }

  public void addItem(InvoiceItem item) {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    items.add(item);
    subtotal = subtotal.add(item.getTaxableBase());
    BigDecimal signedDiscount =
        item.getSign() == 1 ? item.getDiscount() : item.getDiscount().negate();
    discountTotal = discountTotal.add(signedDiscount);
    taxTotal = taxTotal.add(item.getTaxAmount());
    total = total.add(item.getTotal());
  }

  public void snapshotIssuer(
      String legalName, String taxIdentifier, String address, String territory) {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    issuerLegalName = legalName;
    issuerTaxIdentifier = taxIdentifier;
    issuerAddress = address;
    fiscalTerritory = territory;
    operationDate = LocalDate.now();
  }

  public void snapshotRecipient(
      String name, String companyName, String taxIdentifier, String address) {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    recipientName = name;
    recipientCompanyName = companyName;
    recipientTaxIdentifier = taxIdentifier;
    recipientAddress = address;
  }

  public void markAsRectification(Invoice original, String reason) {
    markAsRectification(original, reason, "DIFFERENCE", null);
  }

  public void markAsRectification(
      Invoice original, String reason, String mode, String reference) {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    if (original == null || original.getStatus() != InvoiceStatus.ISSUED)
      throw new IllegalArgumentException("Solo se puede rectificar una factura emitida");
    if (reason == null || reason.isBlank())
      throw new IllegalArgumentException("El motivo de rectificación es obligatorio");
    if (mode == null || !mode.matches("DIFFERENCE|PARTIAL|RETURN"))
      throw new IllegalArgumentException("Modo de rectificación no válido");
    documentType = "RECTIFYING_INVOICE";
    rectifiedInvoice = original;
    rectificationReason = reason.trim();
    rectificationMode = mode;
    rectificationReference = reference == null || reference.isBlank() ? null : reference.trim();
    issuerLegalName = original.getIssuerLegalName();
    issuerTaxIdentifier = original.getIssuerTaxIdentifier();
    issuerAddress = original.getIssuerAddress();
    recipientName = original.getRecipientName();
    recipientCompanyName = original.getRecipientCompanyName();
    recipientTaxIdentifier = original.getRecipientTaxIdentifier();
    recipientAddress = original.getRecipientAddress();
    fiscalTerritory = original.getFiscalTerritory();
    operationDate = LocalDate.now();
  }

  public void addRectificationItem(InvoiceItem item) {
    addItem(item);
  }
}
