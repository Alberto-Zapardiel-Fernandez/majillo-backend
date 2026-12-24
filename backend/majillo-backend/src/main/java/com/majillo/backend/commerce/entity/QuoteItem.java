package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="quote_items")
public class QuoteItem { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="quote_id") Quote quote; @ManyToOne(optional=false) @JoinColumn(name="variant_id") ProductVariant variant; @Column(nullable=false) int quantity; @Column(name="unit_price",nullable=false,precision=12,scale=2) BigDecimal unitPrice; @Column(nullable=false,precision=12,scale=2) BigDecimal discount=BigDecimal.ZERO; QuoteItem(Quote q,ProductVariant v,int n,BigDecimal p,BigDecimal d){quote=q;variant=v;quantity=n;unitPrice=p;if(d!=null)discount=d;} }
