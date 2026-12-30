-- The fiscal model uses tax_rates.rate. Keep the legacy column only for
-- compatibility with databases created by the original schema.
UPDATE tax_rates
SET percentage = rate
WHERE percentage IS NULL;

ALTER TABLE tax_rates
    ALTER COLUMN percentage DROP NOT NULL;
