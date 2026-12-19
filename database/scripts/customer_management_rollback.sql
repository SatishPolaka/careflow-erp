-- ============================================================
-- CareFlow ERP - Customer Management Rollback Script
-- WARNING: Drops all customer_mgmt objects (development only)
-- ============================================================

DROP TABLE IF EXISTS customer_mgmt.customer_branches  CASCADE;
DROP TABLE IF EXISTS customer_mgmt.customer_addresses CASCADE;
DROP TABLE IF EXISTS customer_mgmt.customer_contacts  CASCADE;
DROP TABLE IF EXISTS customer_mgmt.customers          CASCADE;
DROP TABLE IF EXISTS customer_mgmt.customer_types     CASCADE;
DROP TABLE IF EXISTS customer_mgmt.currencies         CASCADE;
DROP TABLE IF EXISTS customer_mgmt.system_settings    CASCADE;
DROP FUNCTION IF EXISTS customer_mgmt.next_customer_number();
DROP SEQUENCE IF EXISTS customer_mgmt.customer_number_seq;
DROP SCHEMA IF EXISTS customer_mgmt CASCADE;