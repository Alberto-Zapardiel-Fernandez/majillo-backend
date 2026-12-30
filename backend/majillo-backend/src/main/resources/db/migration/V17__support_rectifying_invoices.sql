ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS rectified_invoice_id UUID REFERENCES invoices(id),
    ADD COLUMN IF NOT EXISTS rectification_reason VARCHAR(500),
    ADD COLUMN IF NOT EXISTS rectification_mode VARCHAR(30);

ALTER TABLE invoice_items
    ADD COLUMN IF NOT EXISTS sign SMALLINT NOT NULL DEFAULT 1,
    ADD CONSTRAINT chk_invoice_items_sign CHECK (sign IN (-1, 1));

CREATE INDEX IF NOT EXISTS idx_invoices_rectified_invoice_id
    ON invoices(rectified_invoice_id);
