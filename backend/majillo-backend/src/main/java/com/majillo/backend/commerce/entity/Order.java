package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="orders")
public class Order { @Id @GeneratedValue UUID id; @ManyToOne @JoinColumn(name="client_id") Client client; @ManyToOne(optional=false) @JoinColumn(name="warehouse_id") Warehouse warehouse; @Enumerated(EnumType.STRING) @Column(nullable=false) OrderStatus status=OrderStatus.DRAFT; @Column(nullable=false,precision=12,scale=2) BigDecimal discount=BigDecimal.ZERO; @ManyToOne @JoinColumn(name="tax_rate_id") TaxRate taxRate; @Column(nullable=false) Instant createdAt=Instant.now(); Order(Client c,Warehouse w){client=c;warehouse=w;} void confirm(){if(status!=OrderStatus.DRAFT)throw new IllegalStateException("Solo DRAFT puede confirmarse");status=OrderStatus.CONFIRMED;} void cancel(){if(status!=OrderStatus.CONFIRMED)throw new IllegalStateException("Solo CONFIRMED puede cancelarse");status=OrderStatus.CANCELLED;} public void fulfill(){if(status!=OrderStatus.CONFIRMED)throw new IllegalStateException("Solo CONFIRMED puede servirse");status=OrderStatus.FULFILLED;} }
