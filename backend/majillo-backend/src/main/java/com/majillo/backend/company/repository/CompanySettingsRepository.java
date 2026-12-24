package com.majillo.backend.company.repository;

import com.majillo.backend.company.entity.CompanySettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Acceso a la configuración singleton de la empresa.
 */
public interface CompanySettingsRepository extends JpaRepository<CompanySettings, UUID> {
}
