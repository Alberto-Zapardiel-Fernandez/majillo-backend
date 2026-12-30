package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Línea de producto de una compra. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "purchase_items")
public class PurchaseItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "purchase_id")
  Purchase purchase;

  @ManyToOne
  @JoinColumn(name = "offer_id")
  SupplierOffer offer;

  @ManyToOne
  @JoinColumn(name = "variant_id")
  ProductVariant variant;

  @Column(nullable = false)
  int quantity;

  @Column(name = "received_quantity", nullable = false)
  int receivedQuantity;

  @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
  BigDecimal unitCost;

  String description;

  @Column(name = "supplier_sku", length = 100)
  String supplierSku;

  @Column(name = "internal_use", nullable = false)
  boolean internalUse;

  @Column(name = "create_product", nullable = false)
  boolean createProduct;

  public PurchaseItem(
      Purchase p,
      SupplierOffer o,
      ProductVariant v,
      String text,
      String providerSku,
      BigDecimal cost,
      int q,
      boolean forInternalUse,
      boolean shouldCreateProduct) {
    purchase = p;
    offer = o;
    variant = v;
    quantity = q;
    receivedQuantity = 0;
    description = text;
    supplierSku = providerSku;
    unitCost = cost;
    internalUse = forInternalUse;
    createProduct = shouldCreateProduct;
  }
}
