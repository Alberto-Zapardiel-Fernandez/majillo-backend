package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="purchase_items")
public class PurchaseItem { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="purchase_id") Purchase purchase; @ManyToOne(optional=false) @JoinColumn(name="offer_id") SupplierOffer offer; @Column(nullable=false) int quantity; @Column(name="unit_cost",nullable=false,precision=12,scale=2) BigDecimal unitCost; PurchaseItem(Purchase p,SupplierOffer o,int q){purchase=p;offer=o;quantity=q;unitCost=o.getUnitCost();} }
