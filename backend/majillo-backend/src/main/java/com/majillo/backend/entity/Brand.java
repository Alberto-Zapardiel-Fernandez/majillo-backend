package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Marca del catálogo. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "brands")
public class Brand {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(nullable = false)
  private boolean active = true;

  public Brand(String name) {
    this.name = name;
  }

  public void updateName(String name) {
    this.name = name;
  }
}
