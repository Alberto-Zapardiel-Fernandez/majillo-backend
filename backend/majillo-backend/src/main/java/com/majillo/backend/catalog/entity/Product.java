package com.majillo.backend.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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

  @Column(nullable = false)
  @Setter
  private boolean active = true;

  public Product(
      String name, String reference, String description, Category category, Brand brand) {
    this.name = name;
    this.reference = reference;
    this.description = description;
    this.category = category;
    this.brand = brand;
  }

  public void update(
      String name, String reference, String description, Category category, Brand brand) {
    this.name = name;
    this.reference = reference;
    this.description = description;
    this.category = category;
    this.brand = brand;
  }
}
