-- ============================================================
-- CareFlow ERP - Purchasing Management Schema
-- Step 3.9.3
-- ============================================================

CREATE SCHEMA IF NOT EXISTS purchasing_mgmt;
SET search_path TO purchasing_mgmt, public;

-- ---------- suppliers ----------
CREATE TABLE suppliers (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    supplier_number   VARCHAR(20)   NOT NULL,
    supplier_name     VARCHAR(200)  NOT NULL,
    contact_person    VARCHAR(150),
    email             VARCHAR(150),
    phone             VARCHAR(30),
    address_line1     VARCHAR(255),
    city              VARCHAR(100),
    state             VARCHAR(100),
    country           VARCHAR(100),
    postal_code       VARCHAR(20),
    payment_terms     VARCHAR(50),
    tax_id            VARCHAR(100),
    status            VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_suppliers_number UNIQUE (supplier_number),
    CONSTRAINT chk_suppliers_status CHECK (status IN ('ACTIVE','INACTIVE'))
);

CREATE INDEX idx_suppliers_name   ON suppliers (supplier_name);
CREATE INDEX idx_suppliers_status ON suppliers (status);

-- ---------- purchase_orders ----------
CREATE TABLE purchase_orders (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    po_number               VARCHAR(20)   NOT NULL,
    supplier_id             BIGINT        NOT NULL,
    supplier_name           VARCHAR(200)  NOT NULL,
    currency_code           CHAR(3)       NOT NULL DEFAULT 'INR',
    order_date              DATE          NOT NULL,
    expected_delivery_date  DATE,
    status                  VARCHAR(25)   NOT NULL DEFAULT 'DRAFT',
    subtotal                NUMERIC(15,2) NOT NULL DEFAULT 0,
    tax_total               NUMERIC(15,2) NOT NULL DEFAULT 0,
    grand_total             NUMERIC(15,2) NOT NULL DEFAULT 0,
    notes                   VARCHAR(500),
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by              BIGINT,

    CONSTRAINT uq_po_number UNIQUE (po_number),
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id) ON DELETE RESTRICT,
    CONSTRAINT chk_po_status CHECK (status IN
        ('DRAFT','APPROVED','ORDERED','PARTIALLY_RECEIVED','RECEIVED','CANCELLED')),
    CONSTRAINT chk_po_totals CHECK (subtotal >= 0 AND tax_total >= 0 AND grand_total >= 0)
);

CREATE INDEX idx_po_supplier ON purchase_orders (supplier_id);
CREATE INDEX idx_po_status   ON purchase_orders (status);
CREATE INDEX idx_po_date     ON purchase_orders (order_date);

-- ---------- purchase_order_items ----------
CREATE TABLE purchase_order_items (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    purchase_order_id   BIGINT        NOT NULL,
    product_id          BIGINT        NOT NULL,
    product_code        VARCHAR(20)   NOT NULL,
    product_name        VARCHAR(200)  NOT NULL,
    uom_code            VARCHAR(10),
    quantity_ordered    INT           NOT NULL,
    quantity_received   INT           NOT NULL DEFAULT 0,
    unit_cost           NUMERIC(15,2) NOT NULL,
    tax_percentage      NUMERIC(5,2)  NOT NULL DEFAULT 0,
    line_subtotal       NUMERIC(15,2) NOT NULL,
    line_tax            NUMERIC(15,2) NOT NULL,
    line_total          NUMERIC(15,2) NOT NULL,

    CONSTRAINT fk_poi_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE,
    CONSTRAINT chk_poi_qty CHECK (quantity_ordered > 0 AND quantity_received >= 0
                                  AND quantity_received <= quantity_ordered),
    CONSTRAINT chk_poi_cost CHECK (unit_cost >= 0),
    CONSTRAINT chk_poi_tax CHECK (tax_percentage >= 0 AND tax_percentage <= 100)
);

CREATE INDEX idx_poi_po      ON purchase_order_items (purchase_order_id);
CREATE INDEX idx_poi_product ON purchase_order_items (product_id);

-- ---------- po_status_history ----------
CREATE TABLE po_status_history (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    purchase_order_id   BIGINT        NOT NULL,
    from_status         VARCHAR(25),
    to_status           VARCHAR(25)   NOT NULL,
    remarks             VARCHAR(255),
    changed_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    changed_by          BIGINT,

    CONSTRAINT fk_psh_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE
);

CREATE INDEX idx_psh_po ON po_status_history (purchase_order_id);

-- ---------- goods_receipts ----------
CREATE TABLE goods_receipts (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    gr_number           VARCHAR(20)   NOT NULL,
    purchase_order_id   BIGINT        NOT NULL,
    po_number           VARCHAR(20)   NOT NULL,
    warehouse_id        BIGINT        NOT NULL,
    warehouse_code      VARCHAR(20)   NOT NULL,
    received_date       DATE          NOT NULL,
    remarks             VARCHAR(500),
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by          BIGINT,

    CONSTRAINT uq_gr_number UNIQUE (gr_number),
    CONSTRAINT fk_gr_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE RESTRICT
);

CREATE INDEX idx_gr_po ON goods_receipts (purchase_order_id);

-- ---------- goods_receipt_items ----------
CREATE TABLE goods_receipt_items (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    goods_receipt_id        BIGINT        NOT NULL,
    purchase_order_item_id  BIGINT        NOT NULL,
    product_id              BIGINT        NOT NULL,
    product_code            VARCHAR(20)   NOT NULL,
    product_name            VARCHAR(200)  NOT NULL,
    quantity_received       INT           NOT NULL,

    CONSTRAINT fk_gri_gr FOREIGN KEY (goods_receipt_id) REFERENCES goods_receipts (id) ON DELETE CASCADE,
    CONSTRAINT fk_gri_poi FOREIGN KEY (purchase_order_item_id) REFERENCES purchase_order_items (id) ON DELETE RESTRICT,
    CONSTRAINT chk_gri_qty CHECK (quantity_received > 0)
);

CREATE INDEX idx_gri_gr  ON goods_receipt_items (goods_receipt_id);
CREATE INDEX idx_gri_poi ON goods_receipt_items (purchase_order_item_id);

-- ---------- sequences and generators ----------
CREATE SEQUENCE supplier_number_seq START WITH 100001 INCREMENT BY 1;
CREATE SEQUENCE po_number_seq       START WITH 100001 INCREMENT BY 1;
CREATE SEQUENCE gr_number_seq       START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_supplier_number() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('purchasing_mgmt.supplier_number_seq'); RETURN 'SUP-' || n::TEXT; END; $$;

CREATE OR REPLACE FUNCTION next_po_number() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('purchasing_mgmt.po_number_seq'); RETURN 'PO-' || n::TEXT; END; $$;

CREATE OR REPLACE FUNCTION next_gr_number() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('purchasing_mgmt.gr_number_seq'); RETURN 'GR-' || n::TEXT; END; $$;