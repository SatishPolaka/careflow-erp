# Order Management – REST API Contract

**Module:** Order Management  
**Service:** `order-service`  
**Port:** 8083  
**Base Path:** `/api/v1`  
**Version:** Step 3.7.4  
**Depends on:** customer-service (8081), product-service (8082)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8083` |
| API prefix | `/api/v1` |
| Resource root | `/api/v1/orders` |
| Content type | `application/json` |
| Date format | `YYYY-MM-DD` (LocalDate) |
| Date/time format | ISO-8601 with timezone |
| Currency values | Decimal, 2 places |
| Pagination | `?page=0&size=20&sort=orderDate,desc` |
| Cross-service calls | HTTP REST (customer-service 8081, product-service 8082) |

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
    { "field": "items", "message": "must contain at least one item" }
  ],
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Order created |
| 400 Bad Request | Validation error |
| 404 Not Found | Order/Customer/Product not found |
| 409 Conflict | Duplicate or invalid state transition |
| 422 Unprocessable Entity | Business rule violation |
| 500 Internal Server Error | Unexpected failure |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | POST | `/api/v1/orders` | Create order (DRAFT) |
| 2 | GET | `/api/v1/orders/{id}` | Get order detail (header + items + history) |
| 3 | GET | `/api/v1/orders/number/{orderNumber}` | Get by `ORD-100001` |
| 4 | GET | `/api/v1/orders` | List / search / filter orders |
| 5 | PUT | `/api/v1/orders/{id}` | Update draft order (header + items) |
| 6 | PATCH | `/api/v1/orders/{id}/status` | Change order status |
| 7 | GET | `/api/v1/orders/{id}/history` | Status history |
| 8 | GET | `/api/v1/orders/summary` | Summary counts for dashboard cards |

---

## 3. Endpoint Details

### 3.1 Create Order

**POST `/api/v1/orders`**

Request:

```json
{
  "customerId": 1,
  "orderDate": "2026-12-19",
  "expectedDeliveryDate": "2026-12-26",
  "notes": "Urgent hospital order",
  "createdBy": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 10,
      "discountPercentage": 5.00
    },
    {
      "productId": 2,
      "quantity": 25,
      "discountPercentage": 0
    }
  ]
}
```

**Server-side behaviour:**

1. Call `GET http://localhost:8081/api/v1/customers/{customerId}`.
   - If 404 → return `404 Customer not found`.
   - If status is `INACTIVE` or `SUSPENDED` → return `422 Customer is not active`.
2. For each item, call `GET http://localhost:8082/api/v1/products/{productId}`.
   - If 404 → return `404 Product not found: {id}`.
   - If status is `INACTIVE` or `DISCONTINUED` → `422 Product is not active: {id}`.
3. Snapshot customerName, currency, productCode, productName, uomCode, unitPrice = product listPrice, taxPercentage = product taxPercentage.
4. Calculate:
   - `line_subtotal = quantity * unit_price`
   - `line_discount = line_subtotal * discountPercentage / 100`
   - `line_tax = (line_subtotal - line_discount) * taxPercentage / 100`
   - `line_total = line_subtotal - line_discount + line_tax`
   - `subtotal = sum(line_subtotal)`
   - `discount_total = sum(line_discount)`
   - `tax_total = sum(line_tax)`
   - `grand_total = subtotal - discount_total + tax_total`
5. Generate `orderNumber` via `order_mgmt.next_order_number()` (`ORD-100001`).
6. Set `status = DRAFT`.
7. Insert row in `order_status_history`: `from_status = null`, `to_status = DRAFT`, `remarks = "Order created"`.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "orderNumber": "ORD-100001",
    "customerId": 1,
    "customerName": "Apollo Healthcare Centre",
    "currency": { "id": 1, "currencyCode": "INR", "currencySymbol": "₹" },
    "orderDate": "2026-12-19",
    "expectedDeliveryDate": "2026-12-26",
    "status": "DRAFT",
    "subtotal": 1575.00,
    "taxTotal": 78.75,
    "discountTotal": 225.00,
    "grandTotal": 1428.75,
    "notes": "Urgent hospital order",
    "createdAt": "2026-12-19T10:30:00+05:30",
    "updatedAt": "2026-12-19T10:30:00+05:30",
    "items": [
      {
        "id": 1,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "uomCode": "BOX",
        "quantity": 10,
        "unitPrice": 45.00,
        "taxPercentage": 5.00,
        "discountPercentage": 5.00,
        "lineSubtotal": 450.00,
        "lineDiscount": 22.50,
        "lineTax": 21.375,
        "lineTotal": 448.875
      }
    ],
    "statusHistory": [
      { "id": 1, "fromStatus": null, "toStatus": "DRAFT", "remarks": "Order created" }
    ]
  },
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

*(Example numbers illustrative. Real computation server-side.)*

**Validation:**
- `customerId` required, positive
- `orderDate` required, not in the past (allow today)
- `expectedDeliveryDate` optional; if present, `>= orderDate`
- `items` required, at least one; each `productId` positive, `quantity >= 1`
- `discountPercentage` 0–100 optional (default 0)

---

### 3.2 Get Order by ID

**GET `/api/v1/orders/{id}`**

Returns order header + items + statusHistory.

Errors: `404`.

---

### 3.3 Get Order by Number

**GET `/api/v1/orders/number/{orderNumber}`**

Example: `/api/v1/orders/number/ORD-100001`

---

### 3.4 List / Search / Filter Orders

**GET `/api/v1/orders`**

Query params:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Max 100 |
| `sort` | string | `orderDate,desc` | Sort field |
| `search` | string | — | Matches orderNumber / customerName |
| `status` | string | — | `DRAFT`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED` |
| `customerId` | long | — | Filter by customer |
| `dateFrom` | date | — | `orderDate >= dateFrom` |
| `dateTo` | date | — | `orderDate <= dateTo` |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Orders retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "orderNumber": "ORD-100001",
        "customerId": 1,
        "customerName": "Apollo Healthcare Centre",
        "currencyCode": "INR",
        "orderDate": "2026-12-19",
        "status": "DRAFT",
        "grandTotal": 1428.75,
        "itemCount": 2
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

### 3.5 Update Draft Order

**PUT `/api/v1/orders/{id}`**

Only allowed while status is **DRAFT**.

Request body:

```json
{
  "customerId": 1,
  "orderDate": "2026-12-19",
  "expectedDeliveryDate": "2026-12-28",
  "notes": "Updated notes",
  "items": [
    { "productId": 1, "quantity": 15, "discountPercentage": 5.00 }
  ]
}
```

**Server-side behaviour:**
- Fetch order. If status ≠ `DRAFT` → return `409 Cannot modify order in status CONFIRMED/PROCESSING/...`.
- Validate new customer/products via the other services (same rules as create).
- Recompute totals; replace items (delete old `order_items` + insert new).
- Save. No status-history row created (status didn't change).

Response `200 OK` with updated detail.

Errors: `400`, `404`, `409`, `422`.

---

### 3.6 Change Status

**PATCH `/api/v1/orders/{id}/status`**

Request:

```json
{ "status": "CONFIRMED", "remarks": "Customer approved", "changedBy": 1 }
```

Allowed transitions:

| From | To | Notes |
|---|---|---|
| DRAFT | CONFIRMED | |
| DRAFT | CANCELLED | |
| CONFIRMED | PROCESSING | |
| CONFIRMED | CANCELLED | |
| PROCESSING | SHIPPED | |
| PROCESSING | CANCELLED | |
| SHIPPED | DELIVERED | |
| SHIPPED | CANCELLED | Not allowed after shipping |

If the transition is not allowed → return `409 Invalid status transition: {from} → {to}`.

Every successful change writes one row to `order_status_history` (`from_status`, `to_status`, `remarks`, `changed_by`, `changed_at`).

Response `200 OK` with updated detail.

---

### 3.7 Status History

**GET `/api/v1/orders/{id}/history`**

Response `200 OK`:

```json
{
  "success": true,
  "message": "Order history retrieved successfully",
  "data": [
    { "id": 3, "fromStatus": "CONFIRMED", "toStatus": "PROCESSING", "remarks": "Picking started", "changedAt": "2026-12-19T12:00:00+05:30" },
    { "id": 2, "fromStatus": "DRAFT", "toStatus": "CONFIRMED", "remarks": "Customer approved", "changedAt": "2026-12-19T11:00:00+05:30" },
    { "id": 1, "fromStatus": null, "toStatus": "DRAFT", "remarks": "Order created", "changedAt": "2026-12-19T10:30:00+05:30" }
  ],
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

### 3.8 Summary

**GET `/api/v1/orders/summary`**

Response `200 OK`:

```json
{
  "success": true,
  "message": "Order summary retrieved successfully",
  "data": {
    "total": 12,
    "draft": 3,
    "confirmed": 4,
    "processing": 2,
    "shipped": 1,
    "delivered": 1,
    "cancelled": 1
  },
  "timestamp": "2026-12-19T10:30:00+05:30"
}
```

---

## 4. Data Snapshot Rules

When an order is created, the server **copies** these values from customer-service and product-service responses into the order row / item row and **does not re-read** them later:

| Snapshot field | Source |
|---|---|
| `customer_name` | `GET /customers/{id}` → customerName |
| `currency_id`, `currency_code` | `GET /customers/{id}` → currency.id, currency.currencyCode |
| `product_code`, `product_name`, `uom_code` | `GET /products/{id}` → productCode, productName, uom.uomCode |
| `unit_price` | `GET /products/{id}` → listPrice |
| `tax_percentage` | `GET /products/{id}` → taxPercentage |

This guarantees historical orders stay intact even if the customer or product is edited later.

---

## 5. Cross-Service Error Handling

| Case | Response |
|---|---|
| customer-service unreachable | `503 Service Unavailable` — `customer-service is unavailable` |
| product-service unreachable | `503 Service Unavailable` — `product-service is unavailable` |
| customer-service 404 | `404 Customer not found: {id}` |
| product-service 404 | `404 Product not found: {id}` |
| customer INACTIVE/SUSPENDED | `422 Customer is not active: {id}` |
| product INACTIVE/DISCONTINUED | `422 Product is not active: {id}` |
| product-service returns 5xx | `502 Bad Gateway` — `product-service error for product {id}` |

---

## 6. Validation and Business Rules Summary

| Rule | Enforcement |
|---|---|
| `customerId` required; exists; active | OrderService calls customer-service |
| `items` non-empty; each product exists; active | OrderService calls product-service |
| `quantity >= 1`, prices ≥ 0, tax 0–100, discount 0–100 | Bean Validation |
| Totals recomputed server-side; never trust client totals | OrderService recomputation |
| Only DRAFT can be updated | OrderService rule → 409 |
| Status transitions limited to table in 3.6 | OrderService rule → 409 |
| No hard delete | Order service — status CANCELLED instead |
| `order_number` immutable, generated via sequence | DB unique + `next_order_number()` |
| Snapshot fields persist forever | DB columns + insert-time copy |
