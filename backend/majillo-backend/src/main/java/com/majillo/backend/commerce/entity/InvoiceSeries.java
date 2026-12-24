package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="invoice_series")
public class InvoiceSeries { @Id @GeneratedValue UUID id; @Column(nullable=false,unique=true) String code; @Column(name="next_number",nullable=false) long nextNumber=1; @Column(nullable=false) boolean active=true; InvoiceSeries(String c){code=c;} long allocate(){return nextNumber++;} }
