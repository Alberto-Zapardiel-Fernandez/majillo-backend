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

/** Producto lógico, independiente de sus variantes y proveedores. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(length = 100)
  private String reference;

  @Column(columnDefinition = "TEXT")
  private String description;

  @ManyToOne
  @JoinColumn(name = "category_id")
  private Category category;

  @ManyToOne
  @JoinColumn(name = "brand_id")
  private Brand brand;

  @ManyToOne
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  @ManyToOne
  @JoinColumn(name = "default_warehouse_id")
  private Warehouse defaultWarehouse;

  @Column(name = "cost_without_tax", nullable = false, precision = 12, scale = 2)
  private BigDecimal costWithoutTax = BigDecimal.ZERO;

  @Column(name = "base_price", precision = 12, scale = 2)
  private BigDecimal basePrice;

  @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
  private BigDecimal taxRate = BigDecimal.valueOf(21);

  @Column(name = "minimum_stock", nullable = false)
  private int minimumStock;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Column(nullable = false)
  @Setter
  private boolean active = true;

  public Product(
      String name,
      String reference,
      String description,
      Category category,
      Brand brand,
      Supplier supplier,
      Warehouse defaultWarehouse,
      BigDecimal costWithoutTax,
      BigDecimal basePrice,
      BigDecimal taxRate,
      int minimumStock,
      String notes) {
    this.name = name;
    this.reference = reference;
    this.description = description;
    this.category = category;
    this.brand = brand;
    this.supplier = supplier;
    this.defaultWarehouse = defaultWarehouse;
    this.costWithoutTax = costWithoutTax == null ? BigDecimal.ZERO : costWithoutTax;
    this.basePrice = basePrice;
    this.taxRate = taxRate == null ? BigDecimal.valueOf(21) : taxRate;
    this.minimumStock = minimumStock;
    this.notes = notes;
  }

  public void update(
      String name,
      String reference,
      String description,
      Category category,
      Brand brand,
      Supplier supplier,
      Warehouse defaultWarehouse,
      BigDecimal costWithoutTax,
      BigDecimal basePrice,
      BigDecimal taxRate,
      int minimumStock,
      String notes) {
    this.name = name;
    this.reference = reference;
    this.description = description;
    this.category = category;
    this.brand = brand;
    this.supplier = supplier;
    this.defaultWarehouse = defaultWarehouse;
    this.costWithoutTax = costWithoutTax == null ? BigDecimal.ZERO : costWithoutTax;
    this.basePrice = basePrice;
    this.taxRate = taxRate == null ? BigDecimal.valueOf(21) : taxRate;
    this.minimumStock = minimumStock;
    this.notes = notes;
  }
}
