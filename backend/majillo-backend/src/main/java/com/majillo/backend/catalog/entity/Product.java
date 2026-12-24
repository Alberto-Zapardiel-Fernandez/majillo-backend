package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Producto lógico, independiente de sus variantes y proveedores. */
@Getter @NoArgsConstructor @Entity @Table(name="products")
public class Product { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=200) private String name; @Column(length=100) private String reference; @Column(columnDefinition="TEXT") private String description; @ManyToOne @JoinColumn(name="category_id") private Category category; @ManyToOne @JoinColumn(name="brand_id") private Brand brand; @Column(nullable=false) private boolean active=true; public Product(String n,String r,String d,Category c,Brand b){name=n;reference=r;description=d;category=c;brand=b;} }
