package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Almacén físico. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "warehouses")
public class Warehouse {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(nullable = false, length = 30, unique = true)
  private String code;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(nullable = false)
  private boolean active = true;

  public Warehouse(String n, String c, String a) {
    name = n;
    code = c;
    address = a;
  }

  public void update(String n, String c, String a) {
    name = n;
    code = c;
    address = a;
  }
}
