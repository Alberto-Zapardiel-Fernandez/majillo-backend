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
@Table(name = "quote_items")
public class QuoteItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "quote_id")
  Quote quote;

  @ManyToOne(optional = false)
  @JoinColumn(name = "variant_id")
  ProductVariant variant;

  @Column(nullable = false)
  int quantity;

  @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
  BigDecimal unitPrice;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal discount = BigDecimal.ZERO;

  QuoteItem(Quote q, ProductVariant v, int n, BigDecimal p, BigDecimal d) {
    quote = q;
    variant = v;
    quantity = n;
    unitPrice = p;
    if (d != null) discount = d;
  }
}
