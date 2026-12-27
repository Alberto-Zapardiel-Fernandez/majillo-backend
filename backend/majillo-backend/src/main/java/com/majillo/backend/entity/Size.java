package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Talla normalizada. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "product_sizes")
public class Size {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 30)
  private String code;

  @Column(nullable = false, length = 50)
  private String name;

  public Size(String code, String name) {
    this.code = code;
    this.name = name;
  }

  public void update(String code, String name) {
    this.code = code;
    this.name = name;
  }
}
