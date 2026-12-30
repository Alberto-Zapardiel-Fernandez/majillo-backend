package com.majillo.backend.entity;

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

/** Línea de devolución y su decisión independiente de reintroducir stock. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "customer_return_items")
public class CustomerReturnItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "return_id")
  CustomerReturn customerReturn;

  @ManyToOne(optional = false)
  @JoinColumn(name = "order_item_id")
  OrderItem orderItem;

  @Column(nullable = false)
  int quantity;

  @Column(nullable = false)
  boolean restock;

  @Column(name = "stock_adjusted", nullable = false)
  boolean stockAdjusted;

  public CustomerReturnItem(
      CustomerReturn customerReturn, OrderItem orderItem, int quantity, boolean restock) {
    if (quantity <= 0) throw new IllegalArgumentException("La cantidad devuelta debe ser positiva");
    this.customerReturn = customerReturn;
    this.orderItem = orderItem;
    this.quantity = quantity;
    this.restock = restock;
  }

  public void markStockAdjusted() {
    if (!restock) throw new IllegalStateException("La línea no está marcada para reponer stock");
    stockAdjusted = true;
  }
}
