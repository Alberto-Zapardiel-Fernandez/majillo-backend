-- Current tax rates are identified by code and rate. The original validity
-- dates are retained for compatibility but are not required by the current API.
ALTER TABLE tax_rates
    ALTER COLUMN valid_from DROP NOT NULL;
