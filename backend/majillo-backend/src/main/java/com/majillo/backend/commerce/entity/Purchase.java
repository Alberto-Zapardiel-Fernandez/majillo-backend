package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="purchases")
public class Purchase { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="supplier_id") Supplier supplier; @ManyToOne(optional=false) @JoinColumn(name="warehouse_id") Warehouse warehouse; @Enumerated(EnumType.STRING) @Column(nullable=false) PurchaseStatus status=PurchaseStatus.DRAFT; @Column(name="ordered_at",nullable=false) Instant orderedAt=Instant.now(); Instant receivedAt; String notes; Purchase(Supplier s,Warehouse w){supplier=s;warehouse=w;} void order(){if(status!=PurchaseStatus.DRAFT)throw new IllegalStateException("Solo una compra DRAFT puede pedirse");status=PurchaseStatus.ORDERED;orderedAt=Instant.now();} void receive(){if(status!=PurchaseStatus.ORDERED)throw new IllegalStateException("La compra debe estar ORDERED");status=PurchaseStatus.RECEIVED;receivedAt=Instant.now();} }
