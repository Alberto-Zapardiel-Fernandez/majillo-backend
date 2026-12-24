package com.majillo.backend.catalog.entity;
import jakarta.persistence.*; import lombok.*; import java.util.UUID;
/** Almacén físico. */
@Getter @NoArgsConstructor @Entity @Table(name="warehouses")
public class Warehouse { @Id @GeneratedValue private UUID id; @Column(nullable=false,length=150) private String name; @Column(nullable=false,length=30,unique=true) private String code; @Column(columnDefinition="TEXT") private String address; @Column(nullable=false) private boolean active=true; public Warehouse(String n,String c,String a){name=n;code=c;address=a;} }
