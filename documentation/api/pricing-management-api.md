# Pricing Management – REST API Contract

**Module:** Pricing Management  
**Service:** `pricing-service`  
**Port:** 8087  
**Base Path:** `/api/v1`  
**Version:** Step 3.11.4  
**Depends on:** product-service (8082)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8087` |
| API prefix | `/api/v1` |
| Content type | `application/json` |
| Date format | `YYYY-MM-DD` |
| Date/time format | ISO-8601 with timezone |
| Pagination | `?page=0&size=20&sort=productName,asc` |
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
  "errors": [ { "field": "unitPrice", "message": "must be >= 0" } ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Price book / rule created |
| 400 Bad Request | Validation error |
| 404 Not Found | Rule / Book / Product not found |
| 409 Conflict | Duplicate book code or rule for (book, product, customer) |
| 422 Unprocessable Entity | Business rule violation |
| 503 Service Unavailable | product-service unavailable |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | GET | `/api/v1/price-books` | List price books |
| 2 | POST | `/api/v1/price-books` | Create price book |
| 3 | GET | `/api/v1/price-books/{id}` | Get price book |
| 4 | PATCH | `/api/v1/price-books/{id}/status` | Activate / deactivate book |
| 5 | GET | `/api/v1/price-rules` | List/search/filter rules |
| 6 | POST | `/api/v1/price-rules` | Create price rule |
| 7 | GET | `/api/v1/price-rules/{id}` | Get rule |
| 8 | GET | `/api/v1/price-rules/code/{ruleCode}` | Get rule by `PR-100001` |
| 9 | PUT | `/api/v1/price-rules/{id}` | Update rule (writes history) |
| 10 | PATCH | `/api/v1/price-rules/{id}/status` | Activate / deactivate rule |
| 11 | GET | `/api/v1/price-rules/{id}/history` | Rule change history |
| 12 | GET | `/api/v1/pricing/resolve` | Resolve price for product + customer + date |
| 13 | GET | `/api/v1/pricing/summary` | Summary counts |

---

## 3. Endpoint Details

### 3.1 List Price Books

**GET `/api/v1/price-books`**

Query: `?activeOnly=true` (default `true`)

Response `200 OK`:

```json
{
  "success": true,
  "message": "Price books retrieved successfully",
  "data": [
    {
      "id": 1,
      "bookCode": "STD",
      "bookName": "Standard Price Book",
      "description": "Default pricing for all customers",
      "isDefault": true,
      "isActive": true
    }
  ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.2 Create Price Book

**POST `/api/v1/price-books`**

Request:

```json
{
  "bookName": "Premium Hospital Book",
  "description": "Premium tier hospitals",
  "isDefault": false
}
```

Behaviour:
- Generate `bookCode` via `next_price_book_code()` → `PB-005`.
- `isActive = true`.
- If `isDefault = true` and another default exists → clear old default first (only one default book at a time).

Response `201 Created` with price book object.

---

### 3.3 Get Price Book by ID

**GET `/api/v1/price-books/{id}`**

Errors: `404`.

---

### 3.4 Change Price Book Status

**PATCH `/api/v1/price-books/{id}/status`**

Request:

```json
{ "isActive": false }
```

Errors: `404`.

---

### 3.5 List / Search Price Rules

**GET `/api/v1/price-rules`**

Query:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page |
| `size` | int | 20 | Max 100 |
| `sort` | string | `productName,asc` | Sort field |
| `search` | string | — | Matches productName / productCode / ruleCode |
| `priceBookId` | long | — | Filter by book |
| `customerId` | long | — | Filter by customer |
| `activeOnly` | boolean | false | Only active rules |
| `effectiveOn` | date | — | Rules effective on this date (`from <= date <= to` or `to is null`) |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Price rules retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "ruleCode": "PR-100001",
        "priceBookId": 1,
        "priceBookCode": "STD",
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "customerId": null,
        "unitPrice": 45.00,
        "discountPercentage": 5.00,
        "effectiveFrom": "2026-12-01",
        "effectiveTo": null,
        "isActive": true
      }
    ],
    "page": 0, "size": 20, "totalElements": 1, "totalPages": 1,
    "first": true, "last": true
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.6 Create Price Rule

**POST `/api/v1/price-rules`**

Request:

```json
{
  "priceBookId": 1,
  "productId": 1,
  "customerId": null,
  "unitPrice": 45.00,
  "discountPercentage": 5.00,
  "effectiveFrom": "2026-12-01",
  "effectiveTo": null
}
```

Validation:
- `priceBookId`, `productId` required
- `unitPrice >= 0`
- `discountPercentage` 0–100
- `effectiveFrom` required
- if `effectiveTo` present → must be `>= effectiveFrom`

Behaviour:
1. Validate price book exists & active (`404` / `422`).
2. Call `GET http://localhost:8082/api/v1/products/{productId}`. If 404 → `404 Product not found`. If inactive → `422 Product is not active`.
3. Snapshot `productCode`, `productName`.
4. Check uniqueness by `(priceBookId, productId, COALESCE(customerId, 0))` — if conflict → `409 A rule already exists for this (book, product, customer)`.
5. Generate `ruleCode` via `next_price_rule_code()` → `PR-100001`.
6. Insert price rule.
7. Insert price history row (`old_* = null`, `new_* = current values`, reason = `"Rule created"`).

Response `201 Created` with rule detail.

---

### 3.7 Get Rule by ID

**GET `/api/v1/price-rules/{id}`**

---

### 3.8 Get Rule by Code

**GET `/api/v1/price-rules/code/{ruleCode}`**

Example: `/api/v1/price-rules/code/PR-100001`

---

### 3.9 Update Rule

**PUT `/api/v1/price-rules/{id}`**

Request (same fields as create):

```json
{
  "priceBookId": 1,
  "productId": 1,
  "customerId": null,
  "unitPrice": 47.50,
  "discountPercentage": 4.50,
  "effectiveFrom": "2026-12-01",
  "effectiveTo": null
}
```

Behaviour:
- Capture old values first.
- Validate book + product (same as create).
- Check uniqueness if book/product/customer changed.
- Update rule.
- Insert price history row with old/new values and reason (request may optionally include `reason`).
- `updated_at` refreshed.

Response `200 OK` with updated rule.

Errors: `400`, `404`, `409`, `422`.

---

### 3.10 Change Rule Status

**PATCH `/api/v1/price-rules/{id}/status`**

Request: `{ "isActive": false }`

Response `200 OK` with updated rule.

---

### 3.11 Rule History

**GET `/api/v1/price-rules/{id}/history`**

Response `200 OK`:

```json
{
  "success": true,
  "message": "Price history retrieved successfully",
  "data": [
    {
      "id": 2,
      "priceRuleId": 1,
      "oldUnitPrice": 45.00,
      "newUnitPrice": 47.50,
      "oldDiscount": 5.00,
      "newDiscount": 4.50,
      "reason": "Annual revision",
      "changedAt": "2026-12-20T11:00:00+05:30",
      "changedBy": 1
    },
    {
      "id": 1,
      "priceRuleId": 1,
      "oldUnitPrice": null,
      "newUnitPrice": 45.00,
      "oldDiscount": null,
      "newDiscount": 5.00,
      "reason": "Rule created",
      "changedAt": "2026-12-20T10:30:00+05:30",
      "changedBy": 1
    }
  ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.12 Resolve Price

**GET `/api/v1/pricing/resolve`**

Query:
- `productId` (required)
- `customerId` (optional)
- `date` (optional, default today)

Behaviour (resolution order):
1. Find all active rules for `productId` effective on `date`.
2. If `customerId` provided and a **customer-specific** rule exists → use it.
3. Else if a rule exists in the **default price book** (`is_default = true`) for this product → use it.
4. Else pick the first matching rule (lowest id).
5. If no rule → `404 No price rule matches product {productId} on {date}`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Price resolved successfully",
  "data": {
    "productId": 1,
    "productCode": "PROD-100001",
    "productName": "N95 Face Mask",
    "customerId": 1,
    "effectiveOn": "2026-12-20",
    "ruleId": 1,
    "ruleCode": "PR-100001",
    "priceBookCode": "STD",
    "unitPrice": 45.00,
    "discountPercentage": 5.00,
    "netPrice": 42.75
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

(`netPrice = unitPrice * (1 - discountPercentage/100)`)

---

### 3.13 Pricing Summary

**GET `/api/v1/pricing/summary`**

Response:

```json
{
  "success": true,
  "message": "Pricing summary retrieved successfully",
  "data": {
    "priceBookCount": 4,
    "activeRuleCount": 12,
    "customerSpecificRuleCount": 3,
    "defaultBookCode": "STD"
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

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
| Price book exists & active | Service |
| Product exists & active | Service → product-service |
| Unique (book, product, customer) rule | DB partial unique index + service check |
| Discount 0–100 | DB CHECK + Bean Validation |
| effective_to >= effective_from | DB CHECK + service |
| Only one default price book | Service clears old default |
| Every rule create/update writes history | Service writes `price_history` |
| `book_code`, `rule_code` immutable & generated | DB unique + sequences |
| No hard delete | Status-only deactivation |
