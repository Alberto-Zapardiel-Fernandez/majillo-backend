package com.majillo.backend.commerce.entity;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.partner.entity.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter @NoArgsConstructor @Entity @Table(name="tax_rates")
public class TaxRate { @Id @GeneratedValue UUID id; @Column(nullable=false,unique=true) String code; @Column(nullable=false) String name; @Column(nullable=false,precision=5,scale=2) BigDecimal rate; @Column(nullable=false) boolean active=true; TaxRate(String c,String n,BigDecimal r){code=c;name=n;rate=r;} }
