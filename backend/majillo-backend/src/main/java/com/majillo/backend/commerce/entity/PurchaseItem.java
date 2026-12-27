package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.SupplierOffer;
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
@Table(name = "purchase_items")
public class PurchaseItem {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "purchase_id")
  Purchase purchase;

  @ManyToOne(optional = false)
  @JoinColumn(name = "offer_id")
  SupplierOffer offer;

  @Column(nullable = false)
  int quantity;

  @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
  BigDecimal unitCost;

  PurchaseItem(Purchase p, SupplierOffer o, int q) {
    purchase = p;
    offer = o;
    quantity = q;
    unitCost = o.getUnitCost();
  }
}
