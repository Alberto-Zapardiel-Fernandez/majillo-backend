package com.majillo.backend.repository;

import com.majillo.backend.entity.CompanySettings;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la configuración singleton de la empresa. */
public interface CompanySettingsRepository extends JpaRepository<CompanySettings, UUID> {}
