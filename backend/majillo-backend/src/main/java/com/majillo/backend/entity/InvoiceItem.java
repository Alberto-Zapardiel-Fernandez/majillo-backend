package com.majillo.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Snapshot inmutable de una línea incluida en una factura. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "invoice_items")
public class InvoiceItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "invoice_id")
  @JsonIgnore
  Invoice invoice;

  @Column(nullable = false, length = 500)
  String description;

  @Column(length = 100)
  String sku;

  @Column(nullable = false)
  int quantity;

  @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
  BigDecimal unitPrice;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal discount = BigDecimal.ZERO;

  @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
  BigDecimal taxRate;

  @Column(name = "taxable_base", nullable = false, precision = 12, scale = 2)
  BigDecimal taxableBase;

  @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
  BigDecimal taxAmount;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal total;

  @Column(nullable = false)
  short sign = 1;

  @ManyToOne
  @JoinColumn(name = "source_invoice_item_id")
  @JsonIgnore
  InvoiceItem sourceInvoiceItem;

  public InvoiceItem(
      Invoice invoice,
      String description,
      String sku,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal discount,
      BigDecimal taxRate) {
    this(invoice, description, sku, quantity, unitPrice, discount, taxRate, (short) 1);
  }

  public void setSourceInvoiceItem(InvoiceItem sourceInvoiceItem) {
    this.sourceInvoiceItem = sourceInvoiceItem;
  }

  public InvoiceItem(
      Invoice invoice,
      String description,
      String sku,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal discount,
      BigDecimal taxRate,
      short sign) {
    if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
    if (sign != 1 && sign != -1) throw new IllegalArgumentException("Signo fiscal no válido");
    this.invoice = invoice;
    this.description = description;
    this.sku = sku;
    this.quantity = quantity;
    this.unitPrice = scale(unitPrice);
    this.discount = scale(discount == null ? BigDecimal.ZERO : discount);
    this.taxRate = scale(taxRate);
    this.sign = sign;
    this.taxableBase =
        signed(
            scale(this.unitPrice.multiply(BigDecimal.valueOf(quantity)).subtract(this.discount)),
            sign);
    this.taxAmount = signed(scale(this.taxableBase.abs().multiply(this.taxRate).movePointLeft(2)), sign);
    this.total = this.taxableBase.add(this.taxAmount).setScale(2, RoundingMode.HALF_UP);
  }

  private BigDecimal scale(BigDecimal value) {
    if (value == null || value.signum() < 0) {
      throw new IllegalArgumentException("El importe fiscal no puede ser negativo ni nulo");
    }
    return value.setScale(2, RoundingMode.HALF_UP);
  }

  private BigDecimal signed(BigDecimal value, short direction) {
    return direction == 1 ? value : value.negate();
  }
}
