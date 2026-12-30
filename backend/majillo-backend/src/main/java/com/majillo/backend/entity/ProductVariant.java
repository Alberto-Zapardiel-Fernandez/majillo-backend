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
import lombok.Setter;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Variante vendible con talla, color y SKU. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "product_variants")
public class ProductVariant {
  @Id @GeneratedValue private UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "product_id")
  private Product product;

  @ManyToOne
  @JoinColumn(name = "size_id")
  private Size size;

  @ManyToOne
  @JoinColumn(name = "color_id")
  private Color color;

  @Column(length = 100, unique = true)
  private String sku;

  @Column(name = "sale_price", precision = 12, scale = 2)
  private BigDecimal salePrice;

  @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
  private BigDecimal taxRate = BigDecimal.valueOf(21);

  @ManyToOne
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  @ManyToOne
  @JoinColumn(name = "default_warehouse_id")
  private Warehouse defaultWarehouse;

  @Column(name = "stock_minimum", nullable = false)
  private int stockMinimum;

  @Setter
  @Column(nullable = false)
  private boolean active = true;

  public ProductVariant(Product p, Size s, Color c, String k) {
    this(p, s, c, k, null, null, null, null, 0, true);
  }

  public ProductVariant(
      Product p,
      Size s,
      Color c,
      String k,
      BigDecimal price,
      BigDecimal tax,
      Supplier preferredSupplier,
      Warehouse warehouse,
      int minimumStock,
      boolean enabled) {
    product = p;
    size = s;
    color = c;
    sku = k;
    salePrice = price;
    taxRate = tax == null ? BigDecimal.valueOf(21) : tax;
    supplier = preferredSupplier;
    defaultWarehouse = warehouse;
    stockMinimum = minimumStock;
    active = enabled;
  }

  public void update(
      Size nextSize,
      Color nextColor,
      String nextSku,
      BigDecimal price,
      BigDecimal tax,
      Supplier preferredSupplier,
      Warehouse warehouse,
      int minimumStock,
      boolean enabled) {
    size = nextSize;
    color = nextColor;
    sku = nextSku;
    salePrice = price;
    taxRate = tax == null ? BigDecimal.valueOf(21) : tax;
    supplier = preferredSupplier;
    defaultWarehouse = warehouse;
    stockMinimum = minimumStock;
    active = enabled;
  }
}
