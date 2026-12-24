package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Talla normalizada. */
@Getter @NoArgsConstructor @Entity @Table(name="product_sizes")
public class Size { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=30) private String code; @Column(nullable=false,length=50) private String name; public Size(String code,String name){this.code=code;this.name=name;} }
