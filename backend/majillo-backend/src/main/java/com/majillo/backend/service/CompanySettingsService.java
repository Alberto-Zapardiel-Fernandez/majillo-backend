package com.majillo.backend.service;

import com.majillo.backend.api.dto.CompanySettings;
import com.majillo.backend.api.dto.CompanySettingsRequest;
import com.majillo.backend.repository.CompanySettingsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Gestiona la configuración singleton de la empresa. */
@Service
public class CompanySettingsService {

  private final CompanySettingsRepository repository;

  public CompanySettingsService(CompanySettingsRepository repository) {
    this.repository = repository;
  }

  /**
   * Obtiene la configuración actual.
   *
   * @return configuración pública de la empresa
   */
  @Transactional(readOnly = true)
  public CompanySettings get() {
    return toResponse(
        repository
            .findById(com.majillo.backend.entity.CompanySettings.SINGLETON_ID)
            .orElseThrow(
                () ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "La configuración de empresa todavía no está inicializada")));
  }

  /**
   * Crea o actualiza la configuración singleton.
   *
   * @param request datos recibidos desde la API
   * @return configuración persistida
   */
  @Transactional
  public CompanySettings save(CompanySettingsRequest request) {
    String legalName = requireText(request.getLegalName(), "legalName");
    String tradeName = requireText(request.getTradeName(), "tradeName");
    com.majillo.backend.entity.CompanySettings settings =
        repository
            .findById(com.majillo.backend.entity.CompanySettings.SINGLETON_ID)
            .orElseGet(() -> new com.majillo.backend.entity.CompanySettings(legalName, tradeName));

    settings.update(
        legalName,
        tradeName,
        trimToNull(request.getTaxIdentifier()),
        trimToNull(request.getEmail()),
        trimToNull(request.getPhone()),
        trimToNull(request.getWebsite()),
        trimToNull(request.getAddress()),
        trimToNull(request.getLogoPath()),
        valueOrDefault(request.getFiscalCountryCode(), "ES"),
        enumValueOrDefault(request.getFiscalTerritory(), "SPAIN_MAINLAND"),
        valueOrDefault(request.getVatRegime(), "GENERAL"),
        enumValueOrDefault(request.getFiscalProfileStatus(), "PREPARATION"),
        enumValueOrDefault(request.getSifMode(), "PREPARATION"));
    return toResponse(repository.save(settings));
  }

  private CompanySettings toResponse(com.majillo.backend.entity.CompanySettings settings) {
    return new CompanySettings()
        .id(settings.getId())
        .legalName(settings.getLegalName())
        .tradeName(settings.getTradeName())
        .taxIdentifier(settings.getTaxIdentifier())
        .email(settings.getEmail())
        .phone(settings.getPhone())
        .website(settings.getWebsite())
        .address(settings.getAddress())
        .logoPath(settings.getLogoPath())
        .fiscalCountryCode(settings.getFiscalCountryCode())
        .fiscalTerritory(
            com.majillo.backend.api.dto.CompanySettings.FiscalTerritoryEnum.fromValue(
                settings.getFiscalTerritory()))
        .vatRegime(settings.getVatRegime())
        .fiscalProfileStatus(
            com.majillo.backend.api.dto.CompanySettings.FiscalProfileStatusEnum.fromValue(
                settings.getFiscalProfileStatus()))
        .sifMode(
            com.majillo.backend.api.dto.CompanySettings.SifModeEnum.fromValue(
                settings.getSifMode()));
  }

  private String trimToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private String valueOrDefault(String value, String defaultValue) {
    String normalized = trimToNull(value);
    return normalized == null ? defaultValue : normalized;
  }

  private String enumValueOrDefault(Object value, String defaultValue) {
    return value == null ? defaultValue : value.toString();
  }

  private String requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, fieldName + " no puede estar vacío");
    }
    return value.trim();
  }
}
