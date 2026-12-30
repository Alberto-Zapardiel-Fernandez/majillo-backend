CREATE TABLE IF NOT EXISTS supplier_invoices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    purchase_id UUID REFERENCES purchases(id),
    supplier_invoice_number VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    issue_date DATE NOT NULL,
    operation_date DATE,
    due_date DATE,
    currency_code VARCHAR(3) NOT NULL,
    supplier_legal_name VARCHAR(200) NOT NULL,
    supplier_tax_identifier VARCHAR(30),
    supplier_address TEXT,
    subtotal NUMERIC(12,2) NOT NULL,
    discount_total NUMERIC(12,2) NOT NULL,
    tax_total NUMERIC(12,2) NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    notes TEXT,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS supplier_invoice_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_invoice_id UUID NOT NULL REFERENCES supplier_invoices(id) ON DELETE CASCADE,
    description VARCHAR(500) NOT NULL,
    supplier_sku VARCHAR(100),
    quantity INTEGER NOT NULL,
    unit_cost NUMERIC(12,2) NOT NULL,
    discount NUMERIC(12,2) NOT NULL,
    tax_rate NUMERIC(5,2) NOT NULL,
    taxable_base NUMERIC(12,2) NOT NULL,
    tax_amount NUMERIC(12,2) NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    CONSTRAINT chk_supplier_invoice_items_quantity CHECK (quantity > 0)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_supplier_invoice_number
    ON supplier_invoices(supplier_id, supplier_invoice_number);
