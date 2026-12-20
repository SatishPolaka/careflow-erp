# Contract Management – REST API Contract

**Module:** Contract Management  
**Service:** `contract-service`  
**Port:** 8088  
**Base Path:** `/api/v1`  
**Version:** Step 3.12.4  
**Depends on:** product-service (8082)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8088` |
| API prefix | `/api/v1` |
| Content type | `application/json` |
| Date format | `YYYY-MM-DD` |
| Date/time format | ISO-8601 with timezone |
| Pagination | `?page=0&size=20&sort=startDate,desc` |
| Cross-service calls | HTTP REST (product-service 8082) |

### Standard Success Response

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### Standard Error Response

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [ { "field": "endDate", "message": "must be after startDate" } ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Contract created |
| 400 Bad Request | Validation error |
| 404 Not Found | Contract / Product not found |
| 409 Conflict | Invalid status transition |
| 422 Unprocessable Entity | Business rule violation |
| 503 Service Unavailable | product-service unavailable |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | POST | `/api/v1/contracts` | Create contract (DRAFT) |
| 2 | GET | `/api/v1/contracts/{id}` | Contract detail |
| 3 | GET | `/api/v1/contracts/number/{contractNumber}` | Get by `CON-100001` |
| 4 | GET | `/api/v1/contracts` | List / search / filter |
| 5 | PUT | `/api/v1/contracts/{id}` | Update draft contract |
| 6 | PATCH | `/api/v1/contracts/{id}/status` | Change contract status |
| 7 | GET | `/api/v1/contracts/{id}/history` | Status history |
| 8 | GET | `/api/v1/contracts/summary` | Summary counts |

---

## 3. Endpoint Details

### 3.1 Create Contract

**POST `/api/v1/contracts`**

Request:

```json
{
  "customerId": 1,
  "customerName": "Apollo Healthcare Centre",
  "contractName": "Annual Supply Agreement 2026",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31",
  "volumeDiscountPercentage": 5.00,
  "minOrderValue": 10000.00,
  "paymentTerms": "NET_30",
  "notes": "Annual hospital supply contract",
  "createdBy": 1,
  "items": [
    {
      "productId": 1,
      "unitPrice": 42.00,
      "maxQuantity": 10000
    }
  ]
}
```

Validation:
- `customerId` required, positive
- `customerName` required
- `contractName` required, 2–200
- `startDate`, `endDate` required; `endDate >= startDate`
- `volumeDiscountPercentage` 0–100
- `minOrderValue` >= 0
- `items` optional; each `productId` positive, `unitPrice >= 0`, `maxQuantity > 0` if present

Behaviour:
1. Generate `contractNumber` via `next_contract_number()` → `CON-100001`.
2. For each item, call `GET http://localhost:8082/api/v1/products/{productId}`. If 404 → `404 Product not found`. If inactive → `422 Product is not active`. Snapshot `productCode`, `productName`.
3. Set `status = DRAFT`.
4. Insert `contract_status_history` row (`from = null`, `to = DRAFT`, `remarks = "Contract created"`).

Response `201 Created`:

```json
{
  "success": true,
  "message": "Contract created successfully",
  "data": {
    "id": 1,
    "contractNumber": "CON-100001",
    "customerId": 1,
    "customerName": "Apollo Healthcare Centre",
    "contractName": "Annual Supply Agreement 2026",
    "startDate": "2026-01-01",
    "endDate": "2026-12-31",
    "status": "DRAFT",
    "volumeDiscountPercentage": 5.00,
    "minOrderValue": 10000.00,
    "paymentTerms": "NET_30",
    "notes": "Annual hospital supply contract",
    "createdAt": "2026-12-20T10:30:00+05:30",
    "updatedAt": "2026-12-20T10:30:00+05:30",
    "items": [
      {
        "id": 1,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "unitPrice": 42.00,
        "maxQuantity": 10000
      }
    ],
    "statusHistory": [
      { "id": 1, "fromStatus": null, "toStatus": "DRAFT", "remarks": "Contract created" }
    ]
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.2 Get Contract by ID

**GET `/api/v1/contracts/{id}`**

Returns contract detail including `items` and `statusHistory`.

Errors: `404`.

---

### 3.3 Get Contract by Number

**GET `/api/v1/contracts/number/{contractNumber}`**

Example: `/api/v1/contracts/number/CON-100001`

---

### 3.4 List / Search / Filter Contracts

**GET `/api/v1/contracts`**

Query:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page |
| `size` | int | 20 | Max 100 |
| `sort` | string | `startDate,desc` | Sort field |
| `search` | string | — | contractNumber / contractName / customerName |
| `status` | string | — | DRAFT / ACTIVE / EXPIRED / TERMINATED |
| `customerId` | long | — | Filter by customer |
| `activeOn` | date | — | Contracts effective on this date (`start <= date <= end`) |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Contracts retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "contractNumber": "CON-100001",
        "customerId": 1,
        "customerName": "Apollo Healthcare Centre",
        "contractName": "Annual Supply Agreement 2026",
        "startDate": "2026-01-01",
        "endDate": "2026-12-31",
        "status": "DRAFT",
        "volumeDiscountPercentage": 5.00,
        "itemCount": 1
      }
    ],
    "page": 0, "size": 20, "totalElements": 1, "totalPages": 1,
    "first": true, "last": true
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.5 Update Draft Contract

**PUT `/api/v1/contracts/{id}`**

Only allowed while status is `DRAFT`.

Request: same body as create.

Behaviour:
- If status ≠ DRAFT → `409 Cannot modify contract in status {X}`.
- Re-validate products via product-service.
- Replace items.
- Save.

Response `200 OK` with updated detail.

---

### 3.6 Change Contract Status

**PATCH `/api/v1/contracts/{id}/status`**

Request:

```json
{ "status": "ACTIVE", "remarks": "Activated for FY 2026", "changedBy": 1 }
```

Allowed transitions:

| From | To |
|---|---|
| DRAFT | ACTIVE, TERMINATED |
| ACTIVE | TERMINATED, EXPIRED |
| EXPIRED | — |
| TERMINATED | — |

- Cannot modify ACTIVE/EXPIRED/TERMINATED contracts.
- `EXPIRED` typically set when endDate has passed; manual override allowed from ACTIVE.

Every change writes `contract_status_history`.

Response `200 OK` with updated detail.

---

### 3.7 Contract Status History

**GET `/api/v1/contracts/{id}/history`**

Response `200 OK` with list of status changes.

---

### 3.8 Contract Summary

**GET `/api/v1/contracts/summary`**

Response:

```json
{
  "success": true,
  "message": "Contract summary retrieved successfully",
  "data": {
    "totalContracts": 6,
    "draft": 1,
    "active": 3,
    "expired": 1,
    "terminated": 1,
    "activeDiscountAvg": 4.50
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

(`activeDiscountAvg` = average volume discount of ACTIVE contracts, or 0 if none)

---

## 4. Cross-Service Error Handling

| Case | Response |
|---|---|
| product-service unreachable | `503 Service Unavailable` — `product-service is unavailable` |
| product 404 | `404 Product not found: {id}` |
| product INACTIVE / DISCONTINUED | `422 Product is not active: {id}` |

---

## 5. Validation and Business Rules Summary

| Rule | Enforcement |
|---|---|
| Only DRAFT editable | Service → 409 |
| Status transitions limited (see 3.6) | Service → 409 |
| `endDate >= startDate` | DB CHECK + Bean Validation |
| Discount 0–100 | DB CHECK + Bean Validation |
| Products exist & active on create/update | Service → product-service |
| Every status change writes history | Service writes `contract_status_history` |
| `contract_number` immutable & generated `CON-100001` | DB unique + sequence |
| No hard delete | Status-only changes |
| Items optional | Header-only flat-discount contract allowed |
