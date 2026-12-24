package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Color normalizado. */
@Getter @NoArgsConstructor @Entity @Table(name="product_colors")
public class Color { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=30) private String code; @Column(nullable=false,length=50) private String name; @Column(name="hex_code",length=7) private String hexCode; public Color(String code,String name,String hexCode){this.code=code;this.name=name;this.hexCode=hexCode;} }
