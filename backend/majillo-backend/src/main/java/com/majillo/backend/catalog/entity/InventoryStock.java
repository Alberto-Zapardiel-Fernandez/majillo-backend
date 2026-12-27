package com.majillo.backend.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Existencia actual derivada de movimientos. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "inventory_stock")
public class InventoryStock {
  @Id @GeneratedValue private UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "warehouse_id")
  private Warehouse warehouse;

  @ManyToOne(optional = false)
  @JoinColumn(name = "variant_id")
  private ProductVariant variant;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt = Instant.now();

  public InventoryStock(Warehouse w, ProductVariant v, int q) {
    warehouse = w;
    variant = v;
    quantity = q;
  }

  public void adjust(int d) {
    if (quantity + d < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
    quantity += d;
    updatedAt = Instant.now();
  }
}
