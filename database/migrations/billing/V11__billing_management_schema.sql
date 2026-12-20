-- ============================================================
-- CareFlow ERP - Billing Management Schema
-- Step 3.10.3
-- ============================================================

CREATE SCHEMA IF NOT EXISTS billing_mgmt;
SET search_path TO billing_mgmt, public;

-- invoices
CREATE TABLE invoices (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_number    VARCHAR(20)   NOT NULL,
    customer_id       BIGINT        NOT NULL,
    customer_name     VARCHAR(200)  NOT NULL,
    order_id          BIGINT,
    order_number      VARCHAR(20),
    currency_code     CHAR(3)       NOT NULL DEFAULT 'INR',
    invoice_date      DATE          NOT NULL,
    due_date          DATE,
    status            VARCHAR(25)   NOT NULL DEFAULT 'DRAFT',
    subtotal          NUMERIC(15,2) NOT NULL DEFAULT 0,
    tax_total         NUMERIC(15,2) NOT NULL DEFAULT 0,
    discount_total    NUMERIC(15,2) NOT NULL DEFAULT 0,
    grand_total       NUMERIC(15,2) NOT NULL DEFAULT 0,
    amount_paid       NUMERIC(15,2) NOT NULL DEFAULT 0,
    balance_due       NUMERIC(15,2) NOT NULL DEFAULT 0,
    notes             VARCHAR(500),
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by        BIGINT,

    CONSTRAINT uq_invoices_number UNIQUE (invoice_number),
    CONSTRAINT chk_invoices_status CHECK (status IN
        ('DRAFT','ISSUED','PARTIALLY_PAID','PAID','CANCELLED')),
    CONSTRAINT chk_invoices_amounts CHECK (subtotal >= 0 AND tax_total >= 0
        AND discount_total >= 0 AND grand_total >= 0 AND amount_paid >= 0 AND balance_due >= 0)
);

CREATE INDEX idx_invoices_customer ON invoices (customer_id);
CREATE INDEX idx_invoices_status   ON invoices (status);
CREATE INDEX idx_invoices_date     ON invoices (invoice_date);
CREATE INDEX idx_invoices_order    ON invoices (order_id);

-- invoice_items
CREATE TABLE invoice_items (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_id            BIGINT        NOT NULL,
    product_id            BIGINT        NOT NULL,
    product_code          VARCHAR(20)   NOT NULL,
    product_name          VARCHAR(200)  NOT NULL,
    uom_code              VARCHAR(10),
    quantity              INT           NOT NULL,
    unit_price            NUMERIC(15,2) NOT NULL,
    tax_percentage        NUMERIC(5,2)  NOT NULL DEFAULT 0,
    discount_percentage   NUMERIC(5,2)  NOT NULL DEFAULT 0,
    line_subtotal         NUMERIC(15,2) NOT NULL,
    line_discount         NUMERIC(15,2) NOT NULL,
    line_tax              NUMERIC(15,2) NOT NULL,
    line_total            NUMERIC(15,2) NOT NULL,

    CONSTRAINT fk_ii_invoice FOREIGN KEY (invoice_id) REFERENCES invoices (id) ON DELETE CASCADE,
    CONSTRAINT chk_ii_qty CHECK (quantity > 0),
    CONSTRAINT chk_ii_price CHECK (unit_price >= 0),
    CONSTRAINT chk_ii_tax CHECK (tax_percentage >= 0 AND tax_percentage <= 100),
    CONSTRAINT chk_ii_disc CHECK (discount_percentage >= 0 AND discount_percentage <= 100)
);

CREATE INDEX idx_ii_invoice ON invoice_items (invoice_id);

-- invoice_payments
CREATE TABLE invoice_payments (
    id                       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payment_receipt_number   VARCHAR(20)   NOT NULL,
    invoice_id               BIGINT        NOT NULL,
    payment_date             DATE          NOT NULL,
    amount                   NUMERIC(15,2) NOT NULL,
    method                   VARCHAR(20)   NOT NULL,
    reference_no             VARCHAR(50),
    remarks                  VARCHAR(255),
    created_at               TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by               BIGINT,

    CONSTRAINT uq_payments_receipt UNIQUE (payment_receipt_number),
    CONSTRAINT fk_ip_invoice FOREIGN KEY (invoice_id) REFERENCES invoices (id) ON DELETE CASCADE,
    CONSTRAINT chk_ip_amount CHECK (amount > 0),
    CONSTRAINT chk_ip_method CHECK (method IN ('CASH','BANK','CARD','UPI','CHEQUE','OTHER'))
);

CREATE INDEX idx_ip_invoice ON invoice_payments (invoice_id);

-- invoice_status_history
CREATE TABLE invoice_status_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_id  BIGINT        NOT NULL,
    from_status VARCHAR(25),
    to_status   VARCHAR(25)   NOT NULL,
    remarks     VARCHAR(255),
    changed_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    changed_by  BIGINT,

    CONSTRAINT fk_ish_invoice FOREIGN KEY (invoice_id) REFERENCES invoices (id) ON DELETE CASCADE
);

CREATE INDEX idx_ish_invoice ON invoice_status_history (invoice_id);

-- sequences and generators
CREATE SEQUENCE invoice_number_seq   START WITH 100001 INCREMENT BY 1;
CREATE SEQUENCE payment_receipt_seq  START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_invoice_number() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('billing_mgmt.invoice_number_seq'); RETURN 'INV-' || n::TEXT; END; $$;

CREATE OR REPLACE FUNCTION next_payment_receipt() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('billing_mgmt.payment_receipt_seq'); RETURN 'PAY-' || n::TEXT; END; $$;