---

# Customer Management – REST API Contract

**Module:** Customer Management  
**Service:** `customer-service`  
**API Version:** v1  
**Base Path:** `/api/v1`  
**Local Service Port:** `8081`  
**Document Version:** Step 3.5.5

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8081` |
| API prefix | `/api/v1` |
| Resource root | `/api/v1/customers` |
| Content type | `application/json` |
| Date/time format | ISO-8601 with timezone, e.g. `2026-12-16T10:30:00+05:30` |
| Currency values | Decimal, 2 places, e.g. `500000.00` |
| Pagination | `?page=0&size=20&sort=customerName,asc` (0-based page) |
| Auth (later) | Bearer JWT via API Gateway; role-based access |
| Idempotency | Create not idempotent; update uses `PUT` with full body |

### Standard Success Response

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-16T10:30:00+05:30"
}
```

### Standard Error Response

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    { "field": "customerName", "message": "must not be blank" }
  ],
  "timestamp": "2026-12-16T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Resource created |
| 204 No Content | Soft delete succeeded |
| 400 Bad Request | Validation error |
| 404 Not Found | Resource not found |
| 409 Conflict | Duplicate resource |
| 422 Unprocessable Entity | Business rule violation |
| 500 Internal Server Error | Unexpected failure |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | POST | `/api/v1/customers` | Create customer |
| 2 | GET | `/api/v1/customers/{id}` | Get customer by ID |
| 3 | GET | `/api/v1/customers/number/{customerNumber}` | Get by customer number |
| 4 | GET | `/api/v1/customers` | List/search/filter customers |
| 5 | PUT | `/api/v1/customers/{id}` | Update customer |
| 6 | PATCH | `/api/v1/customers/{id}/status` | Change account status |
| 7 | POST | `/api/v1/customers/{id}/contacts` | Add contact |
| 8 | GET | `/api/v1/customers/{id}/contacts` | List contacts |
| 9 | PUT | `/api/v1/customers/{id}/contacts/{contactId}` | Update contact |
| 10 | PATCH | `/api/v1/customers/{id}/contacts/{contactId}/primary` | Set primary contact |
| 11 | DELETE | `/api/v1/customers/{id}/contacts/{contactId}` | Deactivate contact |
| 12 | POST | `/api/v1/customers/{id}/addresses` | Add address |
| 13 | GET | `/api/v1/customers/{id}/addresses` | List addresses |
| 14 | PUT | `/api/v1/customers/{id}/addresses/{addressId}` | Update address |
| 15 | PATCH | `/api/v1/customers/{id}/addresses/{addressId}/default-billing` | Set default billing |
| 16 | PATCH | `/api/v1/customers/{id}/addresses/{addressId}/default-shipping` | Set default shipping |
| 17 | DELETE | `/api/v1/customers/{id}/addresses/{addressId}` | Deactivate address |
| 18 | POST | `/api/v1/customers/{id}/branches` | Add branch |
| 19 | GET | `/api/v1/customers/{id}/branches` | List branches |
| 20 | PUT | `/api/v1/customers/{id}/branches/{branchId}` | Update branch |
| 21 | DELETE | `/api/v1/customers/{id}/branches/{branchId}` | Deactivate branch |
| 22 | GET | `/api/v1/lookups/customer-types` | Lookup customer types |
| 23 | GET | `/api/v1/lookups/currencies` | Lookup currencies |
| 24 | GET | `/api/v1/lookups/system-settings` | Lookup system settings |

---

## 3. Endpoint Details

### 3.1 Create Customer

**`POST /api/v1/customers`**

Request:

```json
{
  "customerName": "Apollo Healthcare Centre",
  "customerTypeId": 1,
  "currencyId": 1,
  "registrationNumber": "REG-AP-2026-001",
  "taxIdentificationNumber": "GSTIN27ABCDE1234F1Z5",
  "primaryEmail": "accounts@apollo-example.com",
  "primaryPhone": "+91-9876543210",
  "website": "https://apollo-example.com",
  "paymentTerms": "NET_30",
  "creditLimit": 500000.00,
  "createdBy": 1
}
```

Validation:

| Field | Rule |
|---|---|
| `customerName` | Required, 2–200 chars |
| `customerTypeId` | Required, exists and active |
| `currencyId` | Required, exists and active |
| `primaryEmail` | Optional, valid email |
| `primaryPhone` | Optional, max 30 chars |
| `creditLimit` | Optional, >= 0 |
| `paymentTerms` | Optional, max 50 chars |
| `accountStatus` | Not accepted on create; always `ACTIVE` |

Behaviour:
- Backend generates `customer_number` using `next_customer_number()`.
- `account_status` set to `ACTIVE`.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Customer created successfully",
  "data": {
    "id": 1,
    "customerNumber": "CUST-100001",
    "customerName": "Apollo Healthcare Centre",
    "customerType": { "id": 1, "typeCode": "HOSPITAL", "typeName": "Hospital" },
    "currency": { "id": 1, "currencyCode": "INR", "currencyName": "Indian Rupee", "currencySymbol": "₹" },
    "registrationNumber": "REG-AP-2026-001",
    "taxIdentificationNumber": "GSTIN27ABCDE1234F1Z5",
    "primaryEmail": "accounts@apollo-example.com",
    "primaryPhone": "+91-9876543210",
    "website": "https://apollo-example.com",
    "paymentTerms": "NET_30",
    "creditLimit": 500000.00,
    "accountStatus": "ACTIVE",
    "createdAt": "2026-12-16T10:30:00+05:30",
    "updatedAt": "2026-12-16T10:30:00+05:30"
  },
  "timestamp": "2026-12-16T10:30:00+05:30"
}
```

Errors: `400`, `404` (invalid type/currency).

---

### 3.2 Get Customer by ID

**`GET /api/v1/customers/{id}`**

Response `200 OK`: customer detail including nested `contacts`, `addresses`, `branches` arrays.

Errors: `404`.

---

### 3.3 Get Customer by Customer Number

**`GET /api/v1/customers/number/{customerNumber}`**

Example: `GET /api/v1/customers/number/CUST-100001`

Same response as 3.2.

Errors: `404`.

---

### 3.4 List / Search / Filter Customers

**`GET /api/v1/customers`**

Query parameters:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size, max 100 |
| `sort` | string | `customerName,asc` | Sort field, direction |
| `search` | string | — | Matches name / number / email |
| `status` | string | — | `ACTIVE`, `INACTIVE`, `SUSPENDED` |
| `customerTypeId` | long | — | Filter by type |
| `currencyId` | long | — | Filter by currency |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Customers retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "customerNumber": "CUST-100001",
        "customerName": "Apollo Healthcare Centre",
        "customerType": { "id": 1, "typeCode": "HOSPITAL", "typeName": "Hospital" },
        "currency": { "id": 1, "currencyCode": "INR", "currencyName": "Indian Rupee", "currencySymbol": "₹" },
        "primaryEmail": "accounts@apollo-example.com",
        "primaryPhone": "+91-9876543210",
        "accountStatus": "ACTIVE"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  },
  "timestamp": "2026-12-16T10:30:00+05:30"
}
```

---

### 3.5 Update Customer

**`PUT /api/v1/customers/{id}`**

Request: same editable fields as create, excluding `customerNumber` and `accountStatus`.

Rules:
- `customerNumber` immutable.
- `accountStatus` changed only via 3.6.
- `updatedAt` refreshed automatically.

Response `200 OK` with updated customer.

Errors: `400`, `404`, `422`.

---

### 3.6 Change Customer Status

**`PATCH /api/v1/customers/{id}/status`**

Request:

```json
{ "accountStatus": "SUSPENDED" }
```

Allowed transitions:
- `ACTIVE → INACTIVE`
- `INACTIVE → ACTIVE`
- `ACTIVE → SUSPENDED`
- `SUSPENDED → ACTIVE`
- `SUSPENDED → INACTIVE`

Response `200 OK` with updated customer summary.

---

### 3.7 Contacts

**POST `/api/v1/customers/{id}/contacts`**

```json
{
  "contactName": "Raj Kumar",
  "designation": "Purchase Manager",
  "department": "Purchasing",
  "email": "raj.kumar@apollo-example.com",
  "phone": "+91-9876500001",
  "contactType": "PURCHASE",
  "isPrimary": true
}
```

Rules:
- `contactType` in `PURCHASE`, `FINANCE`, `OPERATIONS`, `PRIMARY`, `OTHER`.
- If `isPrimary = true`, service clears previous primary in the same transaction.

**GET `/api/v1/customers/{id}/contacts`**  
Query: `?activeOnly=true`

**PUT `/api/v1/customers/{id}/contacts/{contactId}`**  
Same body as POST.

**PATCH `/api/v1/customers/{id}/contacts/{contactId}/primary`**  
No body. Sets contact as primary.

**DELETE `/api/v1/customers/{id}/contacts/{contactId}`**  
Soft delete, `204 No Content`.

---

### 3.8 Addresses

**POST `/api/v1/customers/{id}/addresses`**

```json
{
  "addressName": "Head Office Billing",
  "addressType": "BILLING",
  "addressLine1": "Plot 12, Healthcare Park",
  "addressLine2": "Banjara Hills",
  "city": "Hyderabad",
  "state": "Telangana",
  "country": "India",
  "postalCode": "500034",
  "isDefault": true
}
```

Rules:
- `addressType` in `BILLING`, `SHIPPING`, `BOTH`.
- If `isDefault = true`, service clears existing default for that type in the same transaction.

**GET `/api/v1/customers/{id}/addresses`**  
Query: `?addressType=BILLING&activeOnly=true`

**PUT `/api/v1/customers/{id}/addresses/{addressId}`**  
Same body as POST.

**PATCH `/api/v1/customers/{id}/addresses/{addressId}/default-billing`**  
Allowed if address type is `BILLING` or `BOTH`.

**PATCH `/api/v1/customers/{id}/addresses/{addressId}/default-shipping`**  
Allowed if address type is `SHIPPING` or `BOTH`.

**DELETE `/api/v1/customers/{id}/addresses/{addressId}`**  
Soft delete. Returns `422` if referenced by an active branch.

---

### 3.9 Branches

**POST `/api/v1/customers/{id}/branches`**

```json
{
  "branchCode": "HYD-01",
  "branchName": "Hyderabad Distribution Centre",
  "branchManager": "Suresh Rao",
  "phone": "+91-9876500099",
  "email": "hyd.branch@apollo-example.com",
  "addressId": 1
}
```

Rules:
- `branchCode` unique per customer.
- `addressId` must belong to the same customer.

**GET `/api/v1/customers/{id}/branches`**  
Query: `?activeOnly=true`

**PUT `/api/v1/customers/{id}/branches/{branchId}`**

**DELETE `/api/v1/customers/{id}/branches/{branchId}`**  
Soft delete, `204 No Content`.

---

### 3.10 Lookups

**GET `/api/v1/lookups/customer-types`**  
Returns active customer types.

**GET `/api/v1/lookups/currencies`**  
Returns active currencies.

**GET `/api/v1/lookups/system-settings`**  
Returns safe settings only:

```json
{
  "success": true,
  "message": "System settings retrieved successfully",
  "data": {
    "baseCurrency": "INR",
    "organisationName": "CareFlow ERP",
    "defaultCountry": "India"
  },
  "timestamp": "2026-12-16T10:30:00+05:30"
}
```

---

## 4. Validation and Business Rules

| Rule | Enforcement |
|---|---|
| Required fields, lengths, email format | Bean Validation → 400 |
| Customer type / currency exists and active | Service layer → 404 / 422 |
| Customer number unique and generated | Sequence + unique constraint |
| Customer number immutable | Not present in update DTO |
| One primary contact per customer | Partial unique index + service transaction |
| One default billing address | Partial unique index + service transaction |
| One default shipping address | Partial unique index + service transaction |
| Branch address belongs to same customer | Service layer → 422 |
| Cannot deactivate address used by active branch | Service layer → 422 |
| Inactive customer credit limit cannot be increased | Service layer → 422 |
| No hard deletes | All DELETE endpoints set `is_active = false` |
| Financial values numeric | `NUMERIC(15,2)` + JSON decimals |

---
