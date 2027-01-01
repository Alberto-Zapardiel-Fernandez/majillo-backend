ALTER TABLE inventory_movements
    ADD COLUMN IF NOT EXISTS unit_cost NUMERIC(12,2);

CREATE TABLE IF NOT EXISTS fiscal_closures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    period_from DATE NOT NULL,
    period_to DATE NOT NULL,
    sales_base NUMERIC(12,2) NOT NULL,
    sales_tax NUMERIC(12,2) NOT NULL,
    purchases_base NUMERIC(12,2) NOT NULL,
    purchases_tax NUMERIC(12,2) NOT NULL,
    deductible_expenses_tax NUMERIC(12,2) NOT NULL,
    cost_of_goods_sold NUMERIC(12,2) NOT NULL,
    operating_expenses_base NUMERIC(12,2) NOT NULL,
    vat_payable_estimate NUMERIC(12,2) NOT NULL,
    result_after_expenses NUMERIC(12,2) NOT NULL,
    closed_at TIMESTAMPTZ NOT NULL,
    closed_by VARCHAR(320) NOT NULL,
    CONSTRAINT chk_fiscal_closure_period CHECK (period_from <= period_to),
    CONSTRAINT uq_fiscal_closure_period UNIQUE (period_from, period_to)
);

CREATE TABLE IF NOT EXISTS audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor VARCHAR(320) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id UUID,
    details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_audit_events_entity ON audit_events(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_events_created_at ON audit_events(created_at);
