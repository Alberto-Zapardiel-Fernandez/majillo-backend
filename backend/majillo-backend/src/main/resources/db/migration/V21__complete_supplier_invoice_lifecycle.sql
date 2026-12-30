ALTER TABLE supplier_invoices
    ADD COLUMN IF NOT EXISTS document_type VARCHAR(30) NOT NULL DEFAULT 'INVOICE',
    ADD COLUMN IF NOT EXISTS rectified_invoice_id UUID REFERENCES supplier_invoices(id),
    ADD COLUMN IF NOT EXISTS rectification_reason VARCHAR(500),
    ADD COLUMN IF NOT EXISTS payment_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    ADD COLUMN IF NOT EXISTS paid_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS paid_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE supplier_invoice_items
    ADD COLUMN IF NOT EXISTS sign SMALLINT NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS source_invoice_item_id UUID REFERENCES supplier_invoice_items(id),
    ADD CONSTRAINT chk_supplier_invoice_items_sign CHECK (sign IN (-1, 1));

CREATE INDEX IF NOT EXISTS idx_supplier_invoices_rectified_invoice_id
    ON supplier_invoices(rectified_invoice_id);

CREATE TABLE IF NOT EXISTS supplier_payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_invoice_id UUID NOT NULL REFERENCES supplier_invoices(id),
    amount NUMERIC(12,2) NOT NULL,
    payment_date DATE NOT NULL,
    reference VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_supplier_payments_amount CHECK (amount > 0)
);

CREATE INDEX IF NOT EXISTS idx_supplier_payments_invoice_id
    ON supplier_payments(supplier_invoice_id);
