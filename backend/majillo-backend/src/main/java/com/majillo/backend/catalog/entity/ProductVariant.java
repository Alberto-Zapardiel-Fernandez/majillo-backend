package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Variante vendible con talla, color y SKU. */
@Getter @NoArgsConstructor @Entity @Table(name="product_variants")
public class ProductVariant { @Id @GeneratedValue private UUID id; @ManyToOne(optional=false) @JoinColumn(name="product_id") private Product product; @ManyToOne @JoinColumn(name="size_id") private Size size; @ManyToOne @JoinColumn(name="color_id") private Color color; @Column(length=100,unique=true) private String sku; @Column(name="stock_minimum",nullable=false) private int stockMinimum; public ProductVariant(Product p,Size s,Color c,String k){product=p;size=s;color=c;sku=k;} }
