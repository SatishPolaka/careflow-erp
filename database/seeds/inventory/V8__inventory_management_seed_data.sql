-- ============================================================
-- CareFlow ERP - Inventory Management Seed Data
-- ============================================================

SET search_path TO inventory_mgmt, public;

INSERT INTO warehouses (warehouse_code, warehouse_name, city, state, country) VALUES
    ('WH-001', 'Hyderabad Distribution Centre', 'Hyderabad', 'Telangana', 'India'),
    ('WH-002', 'Bangalore Distribution Centre', 'Bangalore', 'Karnataka', 'India'),
    ('WH-003', 'Mumbai Distribution Centre',  'Mumbai',    'Maharashtra', 'India');

-- Bump the sequence so the next auto-generated code is WH-004
SELECT setval('inventory_mgmt.warehouse_code_seq', 4, false);