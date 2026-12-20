-- ============================================================
-- CareFlow ERP - Auth Management Schema
-- Step 3.13.2
-- ============================================================

CREATE SCHEMA IF NOT EXISTS auth_mgmt;
SET search_path TO auth_mgmt, public;

CREATE TABLE roles (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_code   VARCHAR(40)   NOT NULL,
    role_name   VARCHAR(100)  NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_roles_code UNIQUE (role_code)
);

CREATE TABLE users (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username              VARCHAR(50)   NOT NULL,
    password_hash         VARCHAR(100)  NOT NULL,
    full_name             VARCHAR(150)  NOT NULL,
    email                 VARCHAR(150),
    status                VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    must_change_password  BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by            BIGINT,

    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE','INACTIVE'))
);

CREATE INDEX idx_users_status ON users (status);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
);