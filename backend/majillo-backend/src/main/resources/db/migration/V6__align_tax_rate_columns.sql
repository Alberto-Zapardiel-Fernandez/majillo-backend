ALTER TABLE tax_rates
    ADD COLUMN IF NOT EXISTS code VARCHAR(30);

ALTER TABLE tax_rates
    ADD COLUMN IF NOT EXISTS rate NUMERIC(5, 2);

UPDATE tax_rates
SET code = 'TAX_' || SUBSTRING(REPLACE(id::text, '-', '') FROM 1 FOR 8)
WHERE code IS NULL;

UPDATE tax_rates
SET rate = percentage
WHERE rate IS NULL;

ALTER TABLE tax_rates
    ALTER COLUMN code SET NOT NULL,
    ALTER COLUMN rate SET NOT NULL;

ALTER TABLE tax_rates
    ADD CONSTRAINT uq_tax_rates_code UNIQUE (code);
