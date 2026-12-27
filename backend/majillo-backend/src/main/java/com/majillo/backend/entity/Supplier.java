package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Proveedor de Majillo. */
@Entity
@Table(name = "suppliers")
public class Supplier {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(name = "tax_identifier", length = 30)
  private String taxIdentifier;

  @Column(length = 50)
  private String phone;

  @Column(length = 320)
  private String email;

  @Column(length = 500)
  private String website;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Column(nullable = false)
  private boolean active = true;

  protected Supplier() {}

  /**
   * Crea un proveedor activo.
   *
   * @param name nombre del proveedor
   */
  public Supplier(String name) {
    this.name = name;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getTaxIdentifier() {
    return taxIdentifier;
  }

  public String getPhone() {
    return phone;
  }

  public String getEmail() {
    return email;
  }

  public String getWebsite() {
    return website;
  }

  public String getNotes() {
    return notes;
  }

  public boolean isActive() {
    return active;
  }

  public void update(
      String name,
      String taxIdentifier,
      String phone,
      String email,
      String website,
      String notes,
      Boolean active) {
    this.name = name;
    this.taxIdentifier = taxIdentifier;
    this.phone = phone;
    this.email = email;
    this.website = website;
    this.notes = notes;
    if (active != null) {
      this.active = active;
    }
  }

  /** Activa el proveedor para que vuelva a estar disponible en los desplegables. */
  public void activate() {
    this.active = true;
  }

  /** Desactiva el proveedor sin eliminar su histórico. */
  public void deactivate() {
    this.active = false;
  }
}
