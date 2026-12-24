package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Marca del catálogo. */
@Getter @NoArgsConstructor @Entity @Table(name="brands")
public class Brand { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=100) private String name; @Column(nullable=false) private boolean active=true; public Brand(String name){this.name=name;} }
