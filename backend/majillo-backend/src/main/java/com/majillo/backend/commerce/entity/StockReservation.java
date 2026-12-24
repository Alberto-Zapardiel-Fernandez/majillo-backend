package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="stock_reservations")
public class StockReservation { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="warehouse_id") Warehouse warehouse; @ManyToOne(optional=false) @JoinColumn(name="variant_id") ProductVariant variant; @Column(nullable=false) int quantity; @Enumerated(EnumType.STRING) @Column(nullable=false) ReservationStatus status=ReservationStatus.ACTIVE; String reference; @Column(name="created_at",nullable=false) Instant createdAt=Instant.now(); StockReservation(Warehouse w,ProductVariant v,int q,String r){warehouse=w;variant=v;quantity=q;reference=r;} void release(){if(status==ReservationStatus.ACTIVE)status=ReservationStatus.RELEASED;} public void consume(){if(status!=ReservationStatus.ACTIVE)throw new IllegalStateException("La reserva no está activa");status=ReservationStatus.CONSUMED;} }
