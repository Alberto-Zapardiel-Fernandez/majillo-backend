package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.Warehouse;
import com.majillo.backend.partner.entity.Supplier;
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

@Getter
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

  Purchase(Supplier s, Warehouse w) {
    supplier = s;
    warehouse = w;
  }

  void order() {
    if (status != PurchaseStatus.DRAFT)
      throw new IllegalStateException("Solo una compra DRAFT puede pedirse");
    status = PurchaseStatus.ORDERED;
    orderedAt = Instant.now();
  }

  void receive() {
    if (status != PurchaseStatus.ORDERED)
      throw new IllegalStateException("La compra debe estar ORDERED");
    status = PurchaseStatus.RECEIVED;
    receivedAt = Instant.now();
  }
}
