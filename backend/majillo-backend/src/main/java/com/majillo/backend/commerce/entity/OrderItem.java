package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.ProductVariant;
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

@Getter
@NoArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "order_id")
  Order order;

  @ManyToOne(optional = false)
  @JoinColumn(name = "variant_id")
  ProductVariant variant;

  @Column(nullable = false)
  int quantity;

  @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
  BigDecimal unitPrice;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal discount = BigDecimal.ZERO;

  OrderItem(Order o, ProductVariant v, int n, BigDecimal p, BigDecimal d) {
    order = o;
    variant = v;
    quantity = n;
    unitPrice = p;
    if (d != null) discount = d;
  }
}
