package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Movimiento inmutable y obligatorio para cada ajuste. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "inventory_movements")
public class InventoryMovement {
  @Id @GeneratedValue private UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "warehouse_id")
  private Warehouse warehouse;

  @ManyToOne(optional = false)
  @JoinColumn(name = "variant_id")
  private ProductVariant variant;

  @Column(name = "quantity_delta", nullable = false)
  private int quantityDelta;

  @Column(nullable = false, length = 100)
  private String reason;

  @Column(length = 150)
  private String reference;

  @Column(name = "unit_cost", precision = 12, scale = 2)
  private BigDecimal unitCost;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  public InventoryMovement(Warehouse w, ProductVariant v, int d, String r, String ref) {
    this(w, v, d, r, ref, null);
  }

  public InventoryMovement(
      Warehouse w, ProductVariant v, int d, String r, String ref, BigDecimal cost) {
    warehouse = w;
    variant = v;
    quantityDelta = d;
    reason = r;
    reference = ref;
    unitCost = cost;
  }
}
