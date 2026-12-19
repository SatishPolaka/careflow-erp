-- ============================================================
-- CareFlow ERP - Customer Management Schema
-- Step 3.5.4 - PostgreSQL Schema Script (DDL only)
-- ============================================================

CREATE SCHEMA IF NOT EXISTS customer_mgmt;
SET search_path TO customer_mgmt, public;

-- ------------------------------------------------------------
-- 2. system_settings
-- ------------------------------------------------------------
CREATE TABLE system_settings (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    setting_key     VARCHAR(100)  NOT NULL,
    setting_value   VARCHAR(255)  NOT NULL,
    description     VARCHAR(255),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_system_settings_key UNIQUE (setting_key)
);

-- ------------------------------------------------------------
-- 3. currencies
-- ------------------------------------------------------------
CREATE TABLE currencies (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    currency_code   CHAR(3)       NOT NULL,
    currency_name   VARCHAR(100)  NOT NULL,
    currency_symbol VARCHAR(5)    NOT NULL,
    decimal_places  SMALLINT      NOT NULL DEFAULT 2,
    is_active       BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_currencies_code UNIQUE (currency_code),
    CONSTRAINT chk_currencies_decimal_places CHECK (decimal_places BETWEEN 0 AND 4)
);

-- ------------------------------------------------------------
-- 4. customer_types
-- ------------------------------------------------------------
CREATE TABLE customer_types (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type_code   VARCHAR(30)   NOT NULL,
    type_name   VARCHAR(100)  NOT NULL,
    description VARCHAR(255),
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_customer_types_code UNIQUE (type_code)
);

-- ------------------------------------------------------------
-- 5. customers
-- ------------------------------------------------------------
CREATE TABLE customers (
    id                          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_number             VARCHAR(20)   NOT NULL,
    customer_name               VARCHAR(200)  NOT NULL,
    customer_type_id            BIGINT        NOT NULL,
    currency_id                 BIGINT        NOT NULL,
    registration_number         VARCHAR(100),
    tax_identification_number   VARCHAR(100),
    primary_email               VARCHAR(150),
    primary_phone               VARCHAR(30),
    website                     VARCHAR(255),
    payment_terms               VARCHAR(50),
    credit_limit                NUMERIC(15,2) NOT NULL DEFAULT 0,
    account_status              VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at                  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by                  BIGINT,
    CONSTRAINT uq_customers_number UNIQUE (customer_number),
    CONSTRAINT fk_customers_type
        FOREIGN KEY (customer_type_id) REFERENCES customer_types (id) ON DELETE RESTRICT,
    CONSTRAINT fk_customers_currency
        FOREIGN KEY (currency_id) REFERENCES currencies (id) ON DELETE RESTRICT,
    CONSTRAINT chk_customers_status
        CHECK (account_status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    CONSTRAINT chk_customers_credit_limit
        CHECK (credit_limit >= 0)
);

CREATE INDEX idx_customers_name   ON customers (customer_name);
CREATE INDEX idx_customers_type   ON customers (customer_type_id);
CREATE INDEX idx_customers_status ON customers (account_status);
CREATE INDEX idx_customers_email  ON customers (primary_email);

-- ------------------------------------------------------------
-- 6. customer_contacts
-- ------------------------------------------------------------
CREATE TABLE customer_contacts (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id   BIGINT        NOT NULL,
    contact_name  VARCHAR(150)  NOT NULL,
    designation   VARCHAR(100),
    department    VARCHAR(100),
    email         VARCHAR(150),
    phone         VARCHAR(30),
    contact_type  VARCHAR(30)   NOT NULL,
    is_primary    BOOLEAN       NOT NULL DEFAULT FALSE,
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_contacts_customer
        FOREIGN KEY (customer_id) REFERENCES customers (id) ON DELETE CASCADE,
    CONSTRAINT chk_contacts_type
        CHECK (contact_type IN ('PURCHASE', 'FINANCE', 'OPERATIONS', 'PRIMARY', 'OTHER'))
);

CREATE UNIQUE INDEX uq_customer_primary_contact
    ON customer_contacts (customer_id) WHERE is_primary = TRUE;
CREATE INDEX idx_contacts_customer ON customer_contacts (customer_id);

-- ------------------------------------------------------------
-- 7. customer_addresses
-- ------------------------------------------------------------
CREATE TABLE customer_addresses (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id   BIGINT        NOT NULL,
    address_name  VARCHAR(100),
    address_type  VARCHAR(20)   NOT NULL,
    address_line1 VARCHAR(255)  NOT NULL,
    address_line2 VARCHAR(255),
    city          VARCHAR(100)  NOT NULL,
    state         VARCHAR(100)  NOT NULL,
    country       VARCHAR(100)  NOT NULL,
    postal_code   VARCHAR(20)   NOT NULL,
    is_default    BOOLEAN       NOT NULL DEFAULT FALSE,
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_addresses_customer
        FOREIGN KEY (customer_id) REFERENCES customers (id) ON DELETE CASCADE,
    CONSTRAINT chk_addresses_type
        CHECK (address_type IN ('BILLING', 'SHIPPING', 'BOTH'))
);

CREATE UNIQUE INDEX uq_customer_default_billing
    ON customer_addresses (customer_id)
    WHERE is_default = TRUE AND address_type IN ('BILLING', 'BOTH');
CREATE UNIQUE INDEX uq_customer_default_shipping
    ON customer_addresses (customer_id)
    WHERE is_default = TRUE AND address_type IN ('SHIPPING', 'BOTH');
CREATE INDEX idx_addresses_customer ON customer_addresses (customer_id);

-- ------------------------------------------------------------
-- 8. customer_branches
-- ------------------------------------------------------------
CREATE TABLE customer_branches (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id    BIGINT        NOT NULL,
    branch_code    VARCHAR(30)   NOT NULL,
    branch_name    VARCHAR(150)  NOT NULL,
    branch_manager VARCHAR(150),
    phone          VARCHAR(30),
    email          VARCHAR(150),
    address_id     BIGINT,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_branches_customer_code UNIQUE (customer_id, branch_code),
    CONSTRAINT fk_branches_customer
        FOREIGN KEY (customer_id) REFERENCES customers (id) ON DELETE CASCADE,
    CONSTRAINT fk_branches_address
        FOREIGN KEY (address_id) REFERENCES customer_addresses (id) ON DELETE SET NULL
);

CREATE INDEX idx_branches_customer ON customer_branches (customer_id);

-- ------------------------------------------------------------
-- 9. Customer number sequence + function
-- ------------------------------------------------------------
CREATE SEQUENCE customer_number_seq START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_customer_number()
RETURNS VARCHAR(20)
LANGUAGE plpgsql
AS $$
DECLARE
    next_val BIGINT;
BEGIN
    next_val := nextval('customer_mgmt.customer_number_seq');
    RETURN 'CUST-' || next_val::TEXT;
END;
$$;