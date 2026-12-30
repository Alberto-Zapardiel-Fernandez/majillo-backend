package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Compra realizada a un proveedor. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "purchases")
public class Purchase {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  Supplier supplier;

  @ManyToOne(optional = false)
  @JoinColumn(name = "warehouse_id")
  Warehouse warehouse;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  PurchaseStatus status = PurchaseStatus.DRAFT;

  @Column(name = "ordered_at", nullable = false)
  Instant orderedAt = Instant.now();

  Instant receivedAt;
  String notes;

  @Column(nullable = false)
  boolean archived;

  public Purchase(Supplier s, Warehouse w) {
    supplier = s;
    warehouse = w;
  }

  public void order() {
    if (status != PurchaseStatus.DRAFT)
      throw new IllegalStateException("Solo una compra DRAFT puede pedirse");
    status = PurchaseStatus.ORDERED;
    orderedAt = Instant.now();
  }

  public void recordReceipt(boolean complete) {
    if (status != PurchaseStatus.ORDERED
        && status != PurchaseStatus.PARTIALLY_RECEIVED
        && status != PurchaseStatus.RECEIVED) {
      throw new IllegalStateException("La compra no admite una recepción");
    }
    status = complete ? PurchaseStatus.RECEIVED : PurchaseStatus.PARTIALLY_RECEIVED;
    receivedAt = Instant.now();
  }

  /** Completes the legacy full-receipt transition. */
  public void receive() {
    recordReceipt(true);
  }
}
