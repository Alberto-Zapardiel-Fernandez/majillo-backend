package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.Warehouse;
import com.majillo.backend.partner.entity.Client;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
  @Id @GeneratedValue UUID id;

  @ManyToOne
  @JoinColumn(name = "client_id")
  Client client;

  @ManyToOne(optional = false)
  @JoinColumn(name = "warehouse_id")
  Warehouse warehouse;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  OrderStatus status = OrderStatus.DRAFT;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal discount = BigDecimal.ZERO;

  @ManyToOne
  @JoinColumn(name = "tax_rate_id")
  TaxRate taxRate;

  @Column(nullable = false)
  Instant createdAt = Instant.now();

  Order(Client c, Warehouse w) {
    client = c;
    warehouse = w;
  }

  void confirm() {
    if (status != OrderStatus.DRAFT)
      throw new IllegalStateException("Solo DRAFT puede confirmarse");
    status = OrderStatus.CONFIRMED;
  }

  void cancel() {
    if (status != OrderStatus.CONFIRMED)
      throw new IllegalStateException("Solo CONFIRMED puede cancelarse");
    status = OrderStatus.CANCELLED;
  }

  public void fulfill() {
    if (status != OrderStatus.CONFIRMED)
      throw new IllegalStateException("Solo CONFIRMED puede servirse");
    status = OrderStatus.FULFILLED;
  }
}
