# Inventory Management – REST API Contract

**Module:** Inventory Management  
**Service:** `inventory-service`  
**Port:** 8084  
**Base Path:** `/api/v1`  
**Version:** Step 3.8.4  
**Depends on:** product-service (8082)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8084` |
| API prefix | `/api/v1` |
| Content type | `application/json` |
| Date/time format | ISO-8601 with timezone |
| Pagination | `?page=0&size=20&sort=productName,asc` |
| Cross-service calls | HTTP REST (product-service 8082) |

### Standard Success Response

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

### Standard Error Response

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    { "field": "quantity", "message": "must be greater than or equal to 0" }
  ],
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Resource created |
| 204 No Content | Deactivation succeeded |
| 400 Bad Request | Validation error |
| 404 Not Found | Product/Warehouse/Stock row not found |
| 409 Conflict | Duplicate warehouse code / duplicate stock row |
| 422 Unprocessable Entity | Business rule violation (e.g., stock cannot go negative) |
| 503 Service Unavailable | product-service unreachable |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | GET | `/api/v1/warehouses` | List active warehouses |
| 2 | POST | `/api/v1/warehouses` | Create warehouse |
| 3 | GET | `/api/v1/warehouses/{id}` | Get warehouse by id |
| 4 | PATCH | `/api/v1/warehouses/{id}/status` | Activate/deactivate warehouse |
| 5 | GET | `/api/v1/inventory/stock` | List/search stock balances |
| 6 | GET | `/api/v1/inventory/stock/{productId}/{warehouseId}` | Get one stock row |
| 7 | POST | `/api/v1/inventory/stock/opening` | Record opening stock |
| 8 | POST | `/api/v1/inventory/adjustments` | Adjust stock (IN / OUT) |
| 9 | GET | `/api/v1/inventory/transactions` | List stock ledger transactions |
| 10 | GET | `/api/v1/inventory/summary` | Summary counts for dashboard |

---

## 3. Endpoint Details

### 3.1 List Warehouses

**GET `/api/v1/warehouses`**

Query: `?activeOnly=true` (default `true`)

Response `200 OK`:

```json
{
  "success": true,
  "message": "Warehouses retrieved successfully",
  "data": [
    {
      "id": 1,
      "warehouseCode": "WH-001",
      "warehouseName": "Hyderabad Distribution Centre",
      "city": "Hyderabad",
      "state": "Telangana",
      "country": "India",
      "isActive": true
    }
  ],
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

### 3.2 Create Warehouse

**POST `/api/v1/warehouses`**

Request:

```json
{
  "warehouseName": "Chennai Distribution Centre",
  "city": "Chennai",
  "state": "Tamil Nadu",
  "country": "India"
}
```

Validation:
- `warehouseName` required, 2–150
- `city`, `state`, `country` optional, max 100

Behaviour:
- Backend generates `warehouseCode` via `inventory_mgmt.next_warehouse_code()` (e.g., `WH-004`).
- `is_active` = `true`.

Response `201 Created` with warehouse object.

Errors: `400`.

---

### 3.3 Get Warehouse by ID

**GET `/api/v1/warehouses/{id}`**

Response `200 OK` with warehouse object.

Errors: `404`.

---

### 3.4 Change Warehouse Status

**PATCH `/api/v1/warehouses/{id}/status`**

Request:

```json
{ "isActive": false }
```

Response `200 OK` with updated warehouse.

Errors: `404`.

---

### 3.5 List / Search Stock Balances

**GET `/api/v1/inventory/stock`**

Query parameters:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Max 100 |
| `sort` | string | `productName,asc` | Sort field |
| `search` | string | — | Matches productName / productCode |
| `warehouseId` | long | — | Filter by warehouse |
| `lowStockOnly` | boolean | false | Only rows where `quantityOnHand <= reorderLevel` |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Stock retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "uomCode": "BOX",
        "warehouse": {
          "id": 1,
          "warehouseCode": "WH-001",
          "warehouseName": "Hyderabad Distribution Centre"
        },
        "quantityOnHand": 500,
        "reorderLevel": 50,
        "lowStock": false,
        "updatedAt": "2026-12-19T10:30:00+05:30"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  },
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

### 3.6 Get Single Stock Row

**GET `/api/v1/inventory/stock/{productId}/{warehouseId}`**

Response `200 OK` with a single stock row.

Errors: `404`.

---

### 3.7 Record Opening Stock

**POST `/api/v1/inventory/stock/opening`**

Request:

```json
{
  "productId": 1,
  "warehouseId": 1,
  "quantity": 500,
  "reorderLevel": 50,
  "remarks": "Initial load",
  "createdBy": 1
}
```

Validation:
- `productId` required, positive
- `warehouseId` required, positive
- `quantity` required, ≥ 0
- `reorderLevel` optional, ≥ 0 (default 0)

Behaviour:
1. Call `GET http://localhost:8082/api/v1/products/{productId}`. If 404 → `404 Product not found`. If status is `INACTIVE` or `DISCONTINUED` → `422 Product is not active`.
2. Snapshot `productCode`, `productName`, `uomCode`.
3. Validate warehouse exists and is active (`404` / `422`).
4. If a `stock_balances` row exists for (productId, warehouseId): set `quantity_on_hand = quantity` (absolute). Otherwise create one.
5. Insert `inventory_transactions` row:
   - `transaction_type = OPENING`
   - `quantity_delta = quantity_after`
   - `quantity_after = quantity`
   - `remarks`, `created_by`

Response `201 Created` with stock row + transaction summary.

Errors: `400`, `404`, `422`, `503`.

---

### 3.8 Adjust Stock (IN / OUT)

**POST `/api/v1/inventory/adjustments`**

Request:

```json
{
  "productId": 1,
  "warehouseId": 1,
  "delta": -20,
  "remarks": "Damaged stock",
  "createdBy": 1
}
```

Validation:
- `productId`, `warehouseId` required, positive
- `delta` required, non-zero (positive = IN, negative = OUT)

Behaviour:
1. Stock row must already exist for (productId, warehouseId) → if not, `404 Stock row not found`.
2. Compute `newQty = current + delta`.
3. If `newQty < 0` → `422 Insufficient stock` (exact message: `Adjustment would make stock negative: current {X}, delta {Y}`).
4. Update `quantity_on_hand = newQty`.
5. Insert `inventory_transactions` row:
   - `transaction_type` = `ADJUSTMENT_IN` if delta > 0 else `ADJUSTMENT_OUT`
   - `quantity_delta = delta`
   - `quantity_after = newQty`

Response `200 OK` with updated stock row and created transaction.

Errors: `400`, `404`, `422`, `503`.

---

### 3.9 List Transactions

**GET `/api/v1/inventory/transactions`**

Query parameters:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Max 100 |
| `sort` | string | `createdAt,desc` | Sort field |
| `productId` | long | — | Filter by product |
| `warehouseId` | long | — | Filter by warehouse |
| `transactionType` | string | — | OPENING / ADJUSTMENT_IN / ADJUSTMENT_OUT / etc. |

Response `200 OK` with page of transactions:

```json
{
  "success": true,
  "message": "Transactions retrieved successfully",
  "data": {
    "content": [
      {
        "id": 5,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "warehouseId": 1,
        "warehouseCode": "WH-001",
        "transactionType": "ADJUSTMENT_OUT",
        "quantityDelta": -20,
        "quantityAfter": 480,
        "referenceType": null,
        "referenceId": null,
        "remarks": "Damaged stock",
        "createdAt": "2026-12-19T11:00:00+05:30",
        "createdBy": 1
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  },
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

### 3.10 Summary

**GET `/api/v1/inventory/summary`**

Response `200 OK`:

```json
{
  "success": true,
  "message": "Inventory summary retrieved successfully",
  "data": {
    "totalStockRows": 12,
    "totalQuantity": 4500,
    "lowStockCount": 2,
    "warehouseCount": 3
  },
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

## 4. Cross-Service Error Handling

| Case | Response |
|---|---|
| product-service unreachable | `503 Service Unavailable` — `product-service is unavailable` |
| product-service 404 | `404 Product not found: {id}` |
| product INACTIVE / DISCONTINUED | `422 Product is not active: {id}` |
| product-service 5xx | `503 Service Unavailable` — `product-service error: ...` |

---

## 5. Validation and Business Rules Summary

| Rule | Enforcement |
|---|---|
| Product exists & active (validated via product-service) | Service calls product-service |
| Warehouse exists & active | Service checks `WarehouseRepository` |
| Stock never below zero | Service checks before update → 422 |
| Stock balance unique per (product, warehouse) | DB unique constraint + service lookup |
| Opening stock upserts balance row | Service handles create-or-update |
| Every change writes ledger row | Service inserts `inventory_transactions` |
| No hard delete | Status-only deactivation on warehouse; stock rows/transactions never deleted |
| `warehouse_code` immutable, generated `WH-001` | DB unique + `next_warehouse_code()` |
| Snapshot fields persist forever | DB columns + insert-time copy |
