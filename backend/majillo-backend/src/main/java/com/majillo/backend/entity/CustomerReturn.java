package com.majillo.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Devolución operativa independiente de la factura rectificativa. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "customer_returns")
public class CustomerReturn {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "order_id")
  Order order;

  @ManyToOne
  @JoinColumn(name = "invoice_id")
  Invoice invoice;

  @ManyToOne(optional = false)
  @JoinColumn(name = "warehouse_id")
  Warehouse warehouse;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  CustomerReturnStatus status = CustomerReturnStatus.REQUESTED;

  @Column(nullable = false, length = 500)
  String reason;

  @Column(length = 100)
  String reference;

  @Column(name = "created_at", nullable = false)
  Instant createdAt = Instant.now();

  @Column(name = "completed_at")
  Instant completedAt;

  @OneToMany(mappedBy = "customerReturn", cascade = CascadeType.ALL, orphanRemoval = true)
  List<CustomerReturnItem> items = new ArrayList<>();

  public CustomerReturn(Order order, Invoice invoice, Warehouse warehouse, String reason, String reference) {
    this.order = order;
    this.invoice = invoice;
    this.warehouse = warehouse;
    this.reason = reason;
    this.reference = reference;
  }

  public void addItem(CustomerReturnItem item) {
    if (status != CustomerReturnStatus.REQUESTED)
      throw new IllegalStateException("La devolución ya no es editable");
    items.add(item);
  }

  public void receive() {
    if (status != CustomerReturnStatus.REQUESTED)
      throw new IllegalStateException("Solo se puede recibir una devolución solicitada");
    status = CustomerReturnStatus.RECEIVED;
    completedAt = Instant.now();
  }
}
