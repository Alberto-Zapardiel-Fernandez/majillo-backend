package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="order_items")
public class OrderItem { @Id @GeneratedValue UUID id; @ManyToOne(optional=false) @JoinColumn(name="order_id") Order order; @ManyToOne(optional=false) @JoinColumn(name="variant_id") ProductVariant variant; @Column(nullable=false) int quantity; @Column(name="unit_price",nullable=false,precision=12,scale=2) BigDecimal unitPrice; @Column(nullable=false,precision=12,scale=2) BigDecimal discount=BigDecimal.ZERO; OrderItem(Order o,ProductVariant v,int n,BigDecimal p,BigDecimal d){order=o;variant=v;quantity=n;unitPrice=p;if(d!=null)discount=d;} }
