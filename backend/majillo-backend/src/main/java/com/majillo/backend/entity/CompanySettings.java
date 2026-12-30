package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Configuración fiscal y comercial única de Majillo. */
@Entity
@Table(name = "company_settings")
public class CompanySettings {

  /** Identificador estable de la fila singleton. */
  public static final UUID SINGLETON_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Id private UUID id;

  @Column(name = "legal_name", nullable = false, length = 200)
  private String legalName;

  @Column(name = "trade_name", nullable = false, length = 200)
  private String tradeName;

  @Column(name = "tax_identifier", length = 30)
  private String taxIdentifier;

  @Column(length = 320)
  private String email;

  @Column(length = 50)
  private String phone;

  @Column(length = 500)
  private String website;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(name = "logo_path", length = 1000)
  private String logoPath;

  @Column(name = "fiscal_country_code", nullable = false, length = 2)
  private String fiscalCountryCode = "ES";

  @Column(name = "fiscal_territory", nullable = false, length = 30)
  private String fiscalTerritory = "SPAIN_MAINLAND";

  @Column(name = "vat_regime", nullable = false, length = 50)
  private String vatRegime = "GENERAL";

  @Column(name = "fiscal_profile_status", nullable = false, length = 30)
  private String fiscalProfileStatus = "PREPARATION";

  @Column(name = "sif_mode", nullable = false, length = 30)
  private String sifMode = "PREPARATION";

  protected CompanySettings() {}

  /**
   * Crea la configuración singleton.
   *
   * @param legalName razón social
   * @param tradeName nombre comercial
   */
  public CompanySettings(String legalName, String tradeName) {
    this.id = SINGLETON_ID;
    this.legalName = legalName;
    this.tradeName = tradeName;
  }

  public UUID getId() {
    return id;
  }

  public String getLegalName() {
    return legalName;
  }

  public String getTradeName() {
    return tradeName;
  }

  public String getTaxIdentifier() {
    return taxIdentifier;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getWebsite() {
    return website;
  }

  public String getAddress() {
    return address;
  }

  public String getLogoPath() {
    return logoPath;
  }

  public String getFiscalCountryCode() {
    return fiscalCountryCode;
  }

  public String getFiscalTerritory() {
    return fiscalTerritory;
  }

  public String getVatRegime() {
    return vatRegime;
  }

  public String getFiscalProfileStatus() {
    return fiscalProfileStatus;
  }

  public String getSifMode() {
    return sifMode;
  }

  public void update(
      String legalName,
      String tradeName,
      String taxIdentifier,
      String email,
      String phone,
      String website,
      String address,
      String logoPath,
      String fiscalCountryCode,
      String fiscalTerritory,
      String vatRegime,
      String fiscalProfileStatus,
      String sifMode) {
    this.legalName = legalName;
    this.tradeName = tradeName;
    this.taxIdentifier = taxIdentifier;
    this.email = email;
    this.phone = phone;
    this.website = website;
    this.address = address;
    this.logoPath = logoPath;
    this.fiscalCountryCode = fiscalCountryCode;
    this.fiscalTerritory = fiscalTerritory;
    this.vatRegime = vatRegime;
    this.fiscalProfileStatus = fiscalProfileStatus;
    this.sifMode = sifMode;
  }
}
