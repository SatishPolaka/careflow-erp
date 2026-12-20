-- ============================================================
-- CareFlow ERP - Contract Management Schema
-- Step 3.12.3
-- ============================================================

CREATE SCHEMA IF NOT EXISTS contract_mgmt;
SET search_path TO contract_mgmt, public;

CREATE TABLE contracts (
    id                         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_number            VARCHAR(20)   NOT NULL,
    customer_id                BIGINT        NOT NULL,
    customer_name              VARCHAR(200)  NOT NULL,
    contract_name              VARCHAR(200)  NOT NULL,
    start_date                 DATE          NOT NULL,
    end_date                   DATE          NOT NULL,
    status                     VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    volume_discount_percentage NUMERIC(5,2)  NOT NULL DEFAULT 0,
    min_order_value            NUMERIC(15,2) NOT NULL DEFAULT 0,
    payment_terms              VARCHAR(50),
    notes                      VARCHAR(500),
    created_at                 TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at                 TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by                 BIGINT,

    CONSTRAINT uq_contracts_number UNIQUE (contract_number),
    CONSTRAINT chk_contracts_status CHECK (status IN
        ('DRAFT','ACTIVE','EXPIRED','TERMINATED')),
    CONSTRAINT chk_contracts_discount CHECK (volume_discount_percentage >= 0 AND volume_discount_percentage <= 100),
    CONSTRAINT chk_contracts_min_order CHECK (min_order_value >= 0),
    CONSTRAINT chk_contracts_dates CHECK (end_date >= start_date)
);

CREATE INDEX idx_contracts_customer ON contracts (customer_id);
CREATE INDEX idx_contracts_status   ON contracts (status);
CREATE INDEX idx_contracts_dates    ON contracts (start_date, end_date);

CREATE TABLE contract_items (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id   BIGINT        NOT NULL,
    product_id    BIGINT        NOT NULL,
    product_code  VARCHAR(20)   NOT NULL,
    product_name  VARCHAR(200)  NOT NULL,
    unit_price    NUMERIC(15,2) NOT NULL,
    max_quantity  INT,

    CONSTRAINT fk_ci_contract FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT chk_ci_price CHECK (unit_price >= 0),
    CONSTRAINT chk_ci_max_qty CHECK (max_quantity IS NULL OR max_quantity > 0)
);

CREATE INDEX idx_ci_contract ON contract_items (contract_id);
CREATE INDEX idx_ci_product  ON contract_items (product_id);

CREATE TABLE contract_status_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id BIGINT        NOT NULL,
    from_status VARCHAR(20),
    to_status   VARCHAR(20)   NOT NULL,
    remarks     VARCHAR(255),
    changed_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    changed_by  BIGINT,

    CONSTRAINT fk_csh_contract FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE
);

CREATE INDEX idx_csh_contract ON contract_status_history (contract_id);

CREATE SEQUENCE contract_number_seq START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_contract_number() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('contract_mgmt.contract_number_seq'); RETURN 'CON-' || n::TEXT; END; $$;