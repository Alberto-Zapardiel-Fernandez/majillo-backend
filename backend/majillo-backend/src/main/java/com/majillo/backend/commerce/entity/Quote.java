package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="quotes")
public class Quote { @Id @GeneratedValue UUID id; @ManyToOne @JoinColumn(name="client_id") Client client; @Enumerated(EnumType.STRING) @Column(nullable=false) QuoteStatus status=QuoteStatus.DRAFT; @Column(nullable=false,precision=12,scale=2) BigDecimal discount=BigDecimal.ZERO; @ManyToOne @JoinColumn(name="tax_rate_id") TaxRate taxRate; @Column(nullable=false) Instant createdAt=Instant.now(); LocalDate validUntil; Quote(Client c){client=c;} public void transition(QuoteStatus next){if(next==null)throw new IllegalArgumentException("Estado obligatorio"); boolean valid=(status==QuoteStatus.DRAFT&&(next==QuoteStatus.SENT||next==QuoteStatus.REJECTED))||(status==QuoteStatus.SENT&&(next==QuoteStatus.ACCEPTED||next==QuoteStatus.REJECTED||next==QuoteStatus.EXPIRED));if(!valid)throw new IllegalStateException("Transición de presupuesto no válida");status=next;} }
