-- ============================================================
-- CareFlow ERP - Auth Seed Data
-- Roles only — admin user created by auth-service on first startup
-- using env var CAREFLOW_AUTH_BOOTSTRAP_ADMIN_PASSWORD (default Admin@123 for dev)
-- ============================================================

SET search_path TO auth_mgmt, public;

INSERT INTO roles (role_code, role_name, description) VALUES
  ('ADMIN',                       'Administrator',               'Full access and user management'),
  ('SALES_EXECUTIVE',             'Sales Executive',             'Customers, orders, billing'),
  ('WAREHOUSE_MANAGER',           'Warehouse Manager',           'Inventory and goods receipts'),
  ('PURCHASING_MANAGER',          'Purchasing Manager',          'Purchasing, suppliers, contracts'),
  ('FINANCE_EXECUTIVE',           'Finance Executive',           'Billing, payments, pricing'),
  ('CUSTOMER_SERVICE_EXECUTIVE',  'Customer Service Executive',  'Customers, orders (read)');