package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="invoices")
public class Invoice { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="series_id") InvoiceSeries series; @Column(nullable=false) long number; @ManyToOne @JoinColumn(name="order_id") Order order; @Enumerated(EnumType.STRING) @Column(nullable=false) InvoiceStatus status=InvoiceStatus.DRAFT; Instant issuedAt; Invoice(InvoiceSeries s,Order o){series=s;order=o;number=s.allocate();} void issue(){if(status!=InvoiceStatus.DRAFT)throw new IllegalStateException("Factura no editable");status=InvoiceStatus.ISSUED;issuedAt=Instant.now();} }
