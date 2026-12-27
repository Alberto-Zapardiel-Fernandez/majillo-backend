package com.majillo.backend.catalog.entity;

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

/** Oferta independiente de un proveedor para una variante. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "supplier_offers")
public class SupplierOffer {
  @Id @GeneratedValue private UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  private com.majillo.backend.partner.entity.Supplier supplier;

  @ManyToOne(optional = false)
  @JoinColumn(name = "variant_id")
  private ProductVariant variant;

  @Column(name = "supplier_sku", nullable = false, length = 100)
  private String supplierSku;

  @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
  private BigDecimal unitCost;

  @Column(nullable = false, length = 3)
  private String currency = "EUR";

  @Column(nullable = false)
  private boolean active = true;

  public SupplierOffer(
      com.majillo.backend.partner.entity.Supplier s,
      ProductVariant v,
      String k,
      BigDecimal c,
      String cur) {
    supplier = s;
    variant = v;
    supplierSku = k;
    unitCost = c;
    if (cur != null) currency = cur;
  }
}
