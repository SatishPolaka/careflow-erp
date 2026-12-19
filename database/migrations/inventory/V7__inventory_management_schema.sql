-- ============================================================
-- CareFlow ERP - Inventory Management Schema
-- Step 3.8.3 - PostgreSQL DDL
-- ============================================================

CREATE SCHEMA IF NOT EXISTS inventory_mgmt;
SET search_path TO inventory_mgmt, public;

CREATE TABLE warehouses (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    warehouse_code  VARCHAR(20)   NOT NULL,
    warehouse_name  VARCHAR(150)  NOT NULL,
    city            VARCHAR(100),
    state           VARCHAR(100),
    country         VARCHAR(100),
    is_active       BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_warehouses_code UNIQUE (warehouse_code)
);

CREATE TABLE stock_balances (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id         BIGINT        NOT NULL,
    product_code       VARCHAR(20)   NOT NULL,
    product_name       VARCHAR(200)  NOT NULL,
    uom_code           VARCHAR(10),
    warehouse_id       BIGINT        NOT NULL,
    quantity_on_hand   INTEGER       NOT NULL DEFAULT 0,
    reorder_level      INTEGER       NOT NULL DEFAULT 0,
    updated_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_stock_warehouse
        FOREIGN KEY (warehouse_id) REFERENCES warehouses (id) ON DELETE RESTRICT,
    CONSTRAINT uq_stock_product_warehouse UNIQUE (product_id, warehouse_id),
    CONSTRAINT chk_stock_qty CHECK (quantity_on_hand >= 0),
    CONSTRAINT chk_stock_reorder CHECK (reorder_level >= 0)
);

CREATE INDEX idx_stock_product   ON stock_balances (product_id);
CREATE INDEX idx_stock_warehouse ON stock_balances (warehouse_id);

CREATE TABLE inventory_transactions (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id        BIGINT        NOT NULL,
    product_code      VARCHAR(20)   NOT NULL,
    product_name      VARCHAR(200)  NOT NULL,
    warehouse_id      BIGINT        NOT NULL,
    warehouse_code    VARCHAR(20)   NOT NULL,
    transaction_type  VARCHAR(30)   NOT NULL,
    quantity_delta    INTEGER       NOT NULL,
    quantity_after    INTEGER       NOT NULL,
    reference_type    VARCHAR(30),
    reference_id      VARCHAR(50),
    remarks           VARCHAR(255),
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by        BIGINT,

    CONSTRAINT chk_tx_type CHECK (transaction_type IN
        ('OPENING','ADJUSTMENT_IN','ADJUSTMENT_OUT','ORDER_SHIPMENT','PURCHASE_RECEIPT'))
);

CREATE INDEX idx_tx_product   ON inventory_transactions (product_id);
CREATE INDEX idx_tx_warehouse ON inventory_transactions (warehouse_id);
CREATE INDEX idx_tx_type      ON inventory_transactions (transaction_type);

CREATE SEQUENCE warehouse_code_seq START WITH 1 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_warehouse_code()
RETURNS VARCHAR(20)
LANGUAGE plpgsql
AS $$
DECLARE
    next_val BIGINT;
BEGIN
    next_val := nextval('inventory_mgmt.warehouse_code_seq');
    RETURN 'WH-' || LPAD(next_val::TEXT, 3, '0');
END;
$$;