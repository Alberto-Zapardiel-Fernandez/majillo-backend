ALTER TABLE tax_rates
    ADD COLUMN IF NOT EXISTS code VARCHAR(30),
    ADD COLUMN IF NOT EXISTS rate NUMERIC(5, 2);

UPDATE tax_rates
SET
    code = COALESCE(code, 'TAX_' || REPLACE(SUBSTRING(id::text FROM 1 FOR 8), '-', '')),
    rate = COALESCE(rate, percentage);

ALTER TABLE tax_rates
    ALTER COLUMN code SET NOT NULL,
    ALTER COLUMN rate SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_tax_rates_code
    ON tax_rates(code);

ALTER TABLE tax_rates
    ADD CONSTRAINT chk_tax_rates_rate_valid
    CHECK (rate >= 0 AND rate <= 100);
