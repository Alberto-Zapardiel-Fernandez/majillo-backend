package com.majillo.backend.entity;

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

/** Línea fiscal snapshot de una factura recibida. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "supplier_invoice_items")
public class SupplierInvoiceItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_invoice_id")
  SupplierInvoice supplierInvoice;

  @Column(nullable = false, length = 500)
  String description;

  @Column(name = "supplier_sku", length = 100)
  String supplierSku;

  @Column(nullable = false)
  int quantity;

  @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
  BigDecimal unitCost;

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
  SupplierInvoiceItem sourceInvoiceItem;

  public SupplierInvoiceItem(
      SupplierInvoice invoice,
      String description,
      String supplierSku,
      int quantity,
      BigDecimal unitCost,
      BigDecimal discount,
      BigDecimal taxRate) {
    this(invoice, description, supplierSku, quantity, unitCost, discount, taxRate, (short) 1);
  }

  public SupplierInvoiceItem(
      SupplierInvoice invoice,
      String description,
      String supplierSku,
      int quantity,
      BigDecimal unitCost,
      BigDecimal discount,
      BigDecimal taxRate,
      short sign) {
    if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
    if (unitCost == null || unitCost.signum() < 0)
      throw new IllegalArgumentException("El coste debe ser válido");
    if (discount == null || discount.signum() < 0)
      throw new IllegalArgumentException("El descuento debe ser válido");
    if (taxRate == null || taxRate.signum() < 0 || taxRate.compareTo(BigDecimal.valueOf(100)) > 0)
      throw new IllegalArgumentException("El tipo impositivo no es válido");
    if (sign != 1 && sign != -1) throw new IllegalArgumentException("Signo fiscal no válido");
    this.supplierInvoice = invoice;
    this.description = description;
    this.supplierSku = supplierSku;
    this.quantity = quantity;
    this.unitCost = scale(unitCost);
    this.discount = scale(discount);
    this.taxRate = scale(taxRate);
    this.sign = sign;
    BigDecimal base = scale(this.unitCost.multiply(BigDecimal.valueOf(quantity)).subtract(this.discount));
    this.taxableBase = signed(base);
    this.taxAmount = signed(scale(base.multiply(this.taxRate).movePointLeft(2)));
    this.total = scale(this.taxableBase.add(this.taxAmount));
  }

  private BigDecimal signed(BigDecimal value) {
    return sign == 1 ? value : value.negate();
  }

  public void setSourceInvoiceItem(SupplierInvoiceItem sourceInvoiceItem) {
    this.sourceInvoiceItem = sourceInvoiceItem;
  }

  private BigDecimal scale(BigDecimal value) {
    return value.setScale(2, RoundingMode.HALF_UP);
  }
}
