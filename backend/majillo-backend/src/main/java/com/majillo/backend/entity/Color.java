package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Color normalizado. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "product_colors")
public class Color {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 30)
  private String code;

  @Column(nullable = false, length = 50)
  private String name;

  @Column(name = "hex_code", length = 7)
  private String hexCode;

  public Color(String code, String name, String hexCode) {
    this.code = code;
    this.name = name;
    this.hexCode = hexCode;
  }

  public void update(String code, String name, String hexCode) {
    this.code = code;
    this.name = name;
    this.hexCode = hexCode;
  }
}
