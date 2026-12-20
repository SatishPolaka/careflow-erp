# Auth Management – REST API Contract

**Module:** Auth Management  
**Service:** `auth-service`  
**Port:** 8089  
**Base Path:** `/api/v1`  
**Version:** Step 3.13.3  
**JWT:** HS256, header `Authorization: Bearer <token>`

---

## 1. Roles

| Role code | Purpose |
|---|---|
| ADMIN | Full access, user management |
| SALES_EXECUTIVE | Customers, orders, billing |
| WAREHOUSE_MANAGER | Inventory, goods receipts |
| PURCHASING_MANAGER | Purchasing, suppliers, contracts |
| FINANCE_EXECUTIVE | Billing, payments, pricing |
| CUSTOMER_SERVICE_EXECUTIVE | Customers, orders (read) |

---

## 2. Endpoint Summary

| # | Method | Path | Auth | Purpose |
|---|---|---|---|---|
| 1 | POST | `/api/v1/auth/login` | Public | Login → JWT |
| 2 | GET | `/api/v1/auth/me` | Any authenticated | Current user + roles |
| 3 | POST | `/api/v1/auth/change-password` | Any authenticated | Change own password |
| 4 | GET | `/api/v1/auth/admin/users` | ADMIN | List users |
| 5 | POST | `/api/v1/auth/admin/users` | ADMIN | Create user + assign roles |
| 6 | GET | `/api/v1/auth/admin/users/{id}` | ADMIN | Get user by id |
| 7 | PATCH | `/api/v1/auth/admin/users/{id}/status` | ADMIN | Activate / deactivate |
| 8 | PATCH | `/api/v1/auth/admin/users/{id}/roles` | ADMIN | Replace user's roles |
| 9 | PATCH | `/api/v1/auth/admin/users/{id}/reset-password` | ADMIN | Admin sets new password |

---

## 3. Endpoint Details

### 3.1 Login

**POST `/api/v1/auth/login`** (public)

Request:
```json
{ "username": "admin", "password": "Admin@123" }
```

Response `200 OK`:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresInSeconds": 28800,
    "user": {
      "id": 1,
      "username": "admin",
      "fullName": "System Administrator",
      "email": "admin@careflow.local",
      "roles": ["ADMIN"],
      "mustChangePassword": true
    }
  },
  "timestamp": "2026-12-21T10:00:00+05:30"
}
```

Errors:
- `401` — invalid credentials
- `403` — account INACTIVE

---

### 3.2 Me

**GET `/api/v1/auth/me`** (any authenticated)

Response `200 OK`:
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": 1, "username": "admin", "fullName": "System Administrator",
    "email": "admin@careflow.local", "roles": ["ADMIN"], "mustChangePassword": false
  }
}
```

Errors: `401` if no/invalid token.

---

### 3.3 Change own password

**POST `/api/v1/auth/change-password`** (any authenticated)

Request:
```json
{ "currentPassword": "Admin@123", "newPassword": "NewAdmin@2026" }
```

Rules:
- `currentPassword` must match stored hash → else `401`
- `newPassword` min length 8, at least 1 letter and 1 digit
- new password must differ from current
- On success: set `must_change_password = false`

Response `200 OK`:
```json
{ "success": true, "message": "Password changed successfully", "data": null }
```

---

### 3.4 List users (ADMIN)

**GET `/api/v1/auth/admin/users`**

Query: `page`, `size`, `sort=username,asc`, `search` (username/fullName/email), `status` (ACTIVE/INACTIVE), `role` (role code).

Response `200 OK` — page of users with roles.

---

### 3.5 Create user (ADMIN)

**POST `/api/v1/auth/admin/users`**

Request:
```json
{
  "username": "sales1",
  "fullName": "Sales User",
  "email": "sales1@careflow.local",
  "password": "TempPass@123",
  "roles": ["SALES_EXECUTIVE"],
  "mustChangePassword": true
}
```

Rules:
- `username` unique → `409` if exists
- `password` min 8, must contain letter+digit
- `roles` at least one; every role code must exist → `422` if invalid
- New user `status = ACTIVE`
- `must_change_password` defaults to `true` if omitted

Response `201 Created` with created user + roles.

---

### 3.6 Get user by id (ADMIN)

**GET `/api/v1/auth/admin/users/{id}`**

---

### 3.7 Activate / deactivate user (ADMIN)

**PATCH `/api/v1/auth/admin/users/{id}/status`**

Request: `{ "status": "INACTIVE" }`

Rules:
- Cannot deactivate the last remaining ACTIVE ADMIN → `422`
- Cannot deactivate yourself → `422`

Response `200 OK`.

---

### 3.8 Replace user's roles (ADMIN)

**PATCH `/api/v1/auth/admin/users/{id}/roles`**

Request: `{ "roles": ["SALES_EXECUTIVE", "CUSTOMER_SERVICE_EXECUTIVE"] }`

Rules:
- At least one role
- Every code must exist
- Cannot remove `ADMIN` from the last remaining admin → `422`

Response `200 OK` with updated user + roles.

---

### 3.9 Reset password (ADMIN)

**PATCH `/api/v1/auth/admin/users/{id}/reset-password`**

Request: `{ "newPassword": "Reset@123", "mustChangePassword": true }`

Rules:
- Password policy (min 8, letter+digit)
- `must_change_password` defaults to `true`

Response `200 OK`.

---

## 4. JWT

- Algorithm: HS256
- Secret: `${CAREFLOW_JWT_SECRET}` (default in `application.yml` for dev)
- `sub`: username
- Claims: `uid` (userId), `roles` (array), `fullName`
- Expiry: 8 hours (`exp` claim)

Other services validate the same secret.

---

## 5. Bootstrap admin (first startup)

`auth-service` on startup:

1. If user `admin` does not exist:
   - Read password from `careflow.auth.bootstrap-admin-password` (env `CAREFLOW_AUTH_BOOTSTRAP_ADMIN_PASSWORD`, default `Admin@123` in dev)
   - Create `admin` with BCrypt-hashed password
   - Assign `ADMIN` role
   - Set `must_change_password = true`
   - Log WARN: `Bootstrap admin user created — username=admin — please change password after first login`
2. If admin exists → log INFO: `Admin user already exists — skipping bootstrap seeding`

No admin password is ever stored in plain text; no admin is seeded via SQL.

---

## 6. HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 | Success |
| 201 | Created |
| 400 | Validation error |
| 401 | Invalid credentials / missing or invalid token / wrong current password |
| 403 | Forbidden (role not allowed) or account INACTIVE |
| 404 | User or role not found |
| 409 | Username already exists |
| 422 | Business rule (last admin, invalid role code, password policy) |
