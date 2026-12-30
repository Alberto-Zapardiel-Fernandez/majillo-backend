ALTER TABLE company_settings
    ADD COLUMN IF NOT EXISTS fiscal_country_code VARCHAR(2) NOT NULL DEFAULT 'ES',
    ADD COLUMN IF NOT EXISTS fiscal_territory VARCHAR(30) NOT NULL DEFAULT 'SPAIN_MAINLAND',
    ADD COLUMN IF NOT EXISTS vat_regime VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    ADD COLUMN IF NOT EXISTS fiscal_profile_status VARCHAR(30) NOT NULL DEFAULT 'PREPARATION',
    ADD COLUMN IF NOT EXISTS sif_mode VARCHAR(30) NOT NULL DEFAULT 'PREPARATION';

ALTER TABLE tax_rates
    ADD COLUMN IF NOT EXISTS territory_code VARCHAR(30) NOT NULL DEFAULT 'SPAIN_MAINLAND',
    ADD COLUMN IF NOT EXISTS tax_kind VARCHAR(30) NOT NULL DEFAULT 'VAT';

ALTER TABLE invoice_series
    ADD COLUMN IF NOT EXISTS document_type VARCHAR(30) NOT NULL DEFAULT 'INVOICE',
    ADD COLUMN IF NOT EXISTS territory_code VARCHAR(30) NOT NULL DEFAULT 'SPAIN_MAINLAND',
    ADD COLUMN IF NOT EXISTS fiscal_year INTEGER,
    ADD COLUMN IF NOT EXISTS prefix VARCHAR(30),
    ADD COLUMN IF NOT EXISTS number_padding INTEGER NOT NULL DEFAULT 6,
    ADD COLUMN IF NOT EXISTS rectifying BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS fiscal_document_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_type VARCHAR(30) NOT NULL,
    document_id UUID NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    event_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actor_user_id UUID REFERENCES app_users(id),
    details JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE INDEX IF NOT EXISTS idx_fiscal_document_events_document
    ON fiscal_document_events(document_type, document_id, event_at);

CREATE TABLE IF NOT EXISTS billing_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_type VARCHAR(30) NOT NULL,
    document_id UUID NOT NULL,
    record_type VARCHAR(30) NOT NULL,
    record_number BIGINT NOT NULL,
    record_hash VARCHAR(128),
    previous_record_hash VARCHAR(128),
    generated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payload JSONB NOT NULL,
    UNIQUE(document_type, document_id, record_type, record_number)
);

CREATE INDEX IF NOT EXISTS idx_billing_records_document
    ON billing_records(document_type, document_id);

INSERT INTO company_settings (
    id,
    legal_name,
    trade_name,
    fiscal_country_code,
    fiscal_territory,
    vat_regime,
    fiscal_profile_status,
    sif_mode
)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Majillo - perfil provisional',
    'Majillo',
    'ES',
    'SPAIN_MAINLAND',
    'GENERAL',
    'PREPARATION',
    'PREPARATION'
)
ON CONFLICT (id) DO UPDATE SET
    fiscal_country_code = COALESCE(company_settings.fiscal_country_code, EXCLUDED.fiscal_country_code),
    fiscal_territory = COALESCE(company_settings.fiscal_territory, EXCLUDED.fiscal_territory),
    vat_regime = COALESCE(company_settings.vat_regime, EXCLUDED.vat_regime),
    fiscal_profile_status = COALESCE(company_settings.fiscal_profile_status, EXCLUDED.fiscal_profile_status),
    sif_mode = COALESCE(company_settings.sif_mode, EXCLUDED.sif_mode);

INSERT INTO tax_rates (
    code,
    name,
    percentage,
    rate,
    active,
    valid_from,
    territory_code,
    tax_kind
)
VALUES
    ('VAT_ES_21', 'IVA general 21 %', 21.00, 21.00, TRUE, CURRENT_DATE, 'SPAIN_MAINLAND', 'VAT'),
    ('VAT_ES_10', 'IVA reducido 10 %', 10.00, 10.00, TRUE, CURRENT_DATE, 'SPAIN_MAINLAND', 'VAT'),
    ('VAT_ES_04', 'IVA superreducido 4 %', 4.00, 4.00, TRUE, CURRENT_DATE, 'SPAIN_MAINLAND', 'VAT'),
    ('VAT_ES_00', 'Operación sin IVA', 0.00, 0.00, TRUE, CURRENT_DATE, 'SPAIN_MAINLAND', 'VAT'),
    ('IGIC_CANARY_07', 'IGIC general 7 %', 7.00, 7.00, TRUE, CURRENT_DATE, 'CANARY_ISLANDS', 'IGIC'),
    ('EU_REVERSE_CHARGE_00', 'Operación intracomunitaria', 0.00, 0.00, TRUE, CURRENT_DATE, 'EU', 'REVERSE_CHARGE'),
    ('EXPORT_NON_EU_00', 'Exportación fuera de la UE', 0.00, 0.00, TRUE, CURRENT_DATE, 'OUTSIDE_EU', 'EXPORT')
ON CONFLICT (code) DO NOTHING;
