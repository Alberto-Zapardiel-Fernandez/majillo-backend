package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Categoría reutilizable de productos. */
@Getter @NoArgsConstructor @Entity @Table(name="product_categories")
public class Category { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=100) private String name; @Column(nullable=false) private boolean active=true; public Category(String name){this.name=name;} }
