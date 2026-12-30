ALTER TABLE invoice_items
    ADD COLUMN IF NOT EXISTS source_invoice_item_id UUID REFERENCES invoice_items(id);

ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS rectification_reference VARCHAR(100);

CREATE INDEX IF NOT EXISTS idx_invoice_items_source_invoice_item_id
    ON invoice_items(source_invoice_item_id);
