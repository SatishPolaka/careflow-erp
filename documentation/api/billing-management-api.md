# Billing Management – REST API Contract

**Module:** Billing Management  
**Service:** `billing-service`  
**Port:** 8086  
**Base Path:** `/api/v1`  
**Version:** Step 3.10.4  
**Depends on:** order-service (8083), customer-service (8081)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8086` |
| API prefix | `/api/v1` |
| Content type | `application/json` |
| Date format | `YYYY-MM-DD` |
| Date/time format | ISO-8601 with timezone |
| Pagination | `?page=0&size=20&sort=invoiceDate,desc` |
| Cross-service calls | HTTP REST (order-service 8083) |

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
  "errors": [
    { "field": "amount", "message": "must be greater than 0" }
  ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Invoice / payment created |
| 400 Bad Request | Validation error |
| 404 Not Found | Invoice / Order / Customer not found |
| 409 Conflict | Duplicate or invalid status transition |
| 422 Unprocessable Entity | Business rule violation |
| 503 Service Unavailable | Downstream service unavailable |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | POST | `/api/v1/invoices` | Create invoice (manual, DRAFT) |
| 2 | POST | `/api/v1/invoices/from-order/{orderId}` | Create invoice from an order |
| 3 | GET | `/api/v1/invoices/{id}` | Invoice detail (items, payments, history) |
| 4 | GET | `/api/v1/invoices/number/{invoiceNumber}` | Get by `INV-100001` |
| 5 | GET | `/api/v1/invoices` | List / search / filter invoices |
| 6 | PUT | `/api/v1/invoices/{id}` | Update draft invoice |
| 7 | PATCH | `/api/v1/invoices/{id}/status` | Issue / cancel invoice |
| 8 | POST | `/api/v1/invoices/{id}/payments` | Record payment |
| 9 | GET | `/api/v1/invoices/{id}/payments` | List payments for an invoice |
| 10 | GET | `/api/v1/invoices/{id}/history` | Status history |
| 11 | GET | `/api/v1/invoices/summary` | Summary counts + outstanding amount |

---

## 3. Endpoint Details

### 3.1 Create Invoice (Manual)

**POST `/api/v1/invoices`**

Request:

```json
{
  "customerId": 1,
  "customerName": "Apollo Healthcare Centre",
  "orderId": null,
  "orderNumber": null,
  "invoiceDate": "2026-12-20",
  "dueDate": "2026-12-30",
  "notes": "Manual invoice",
  "createdBy": 1,
  "items": [
    {
      "productId": 1,
      "productCode": "PROD-100001",
      "productName": "N95 Face Mask",
      "uomCode": "BOX",
      "quantity": 10,
      "unitPrice": 45.00,
      "taxPercentage": 5.00,
      "discountPercentage": 0
    }
  ]
}
```

Validation:
- `customerId` required, positive
- `customerName` required
- `invoiceDate` required
- `items` required, at least one; each `quantity >= 1`, `unitPrice >= 0`, `taxPercentage 0–100`, `discountPercentage 0–100`

Behaviour:
1. Generate `invoiceNumber` via `next_invoice_number()` → `INV-100001`.
2. Compute line totals:
   - `line_subtotal = quantity * unitPrice`
   - `line_discount = line_subtotal * discountPercentage / 100`
   - `line_tax = (line_subtotal - line_discount) * taxPercentage / 100`
   - `line_total = line_subtotal - line_discount + line_tax`
3. Sum into `subtotal`, `discount_total`, `tax_total`, `grand_total`.
4. Set `amount_paid = 0`, `balance_due = grand_total`.
5. Set `status = DRAFT`.
6. Insert `invoice_status_history`: `from = null`, `to = DRAFT`, `remarks = "Invoice created"`.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Invoice created successfully",
  "data": {
    "id": 1,
    "invoiceNumber": "INV-100001",
    "customerId": 1,
    "customerName": "Apollo Healthcare Centre",
    "orderId": null,
    "orderNumber": null,
    "currencyCode": "INR",
    "invoiceDate": "2026-12-20",
    "dueDate": "2026-12-30",
    "status": "DRAFT",
    "subtotal": 450.00,
    "taxTotal": 22.50,
    "discountTotal": 0.00,
    "grandTotal": 472.50,
    "amountPaid": 0.00,
    "balanceDue": 472.50,
    "notes": "Manual invoice",
    "createdAt": "2026-12-20T10:30:00+05:30",
    "updatedAt": "2026-12-20T10:30:00+05:30",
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
        "discountPercentage": 0,
        "lineSubtotal": 450.00,
        "lineDiscount": 0.00,
        "lineTax": 22.50,
        "lineTotal": 472.50
      }
    ],
    "payments": [],
    "statusHistory": [
      { "id": 1, "fromStatus": null, "toStatus": "DRAFT", "remarks": "Invoice created" }
    ]
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.2 Create Invoice from Order

**POST `/api/v1/invoices/from-order/{orderId}`**

Request (optional body for overrides):

```json
{
  "invoiceDate": "2026-12-20",
  "dueDate": "2026-12-30",
  "notes": "Auto from order",
  "createdBy": 1
}
```

Behaviour:
1. Call `GET http://localhost:8083/api/v1/orders/{orderId}`.
   - 404 → `404 Order not found`.
   - Status must be `CONFIRMED`, `PROCESSING`, `SHIPPED`, or `DELIVERED` — otherwise `409 Order must be confirmed before invoicing`.
2. Snapshot `customerId`, `customerName`, `orderNumber`, `currencyCode`.
3. Copy each order item into invoice item (productId, productCode, productName, uomCode, quantity, unitPrice, taxPercentage, discountPercentage — from order item fields).
4. Compute totals from invoice items (same formula).
5. Status: `DRAFT` (or `ISSUED` — we default to DRAFT; user issues manually).

Response `201 Created` with invoice detail.

Errors: `404`, `409`, `503`.

---

### 3.3 Get Invoice by ID

**GET `/api/v1/invoices/{id}`**

Returns invoice detail with `items`, `payments`, `statusHistory`.

Errors: `404`.

---

### 3.4 Get Invoice by Number

**GET `/api/v1/invoices/number/{invoiceNumber}`**

Example: `/api/v1/invoices/number/INV-100001`

---

### 3.5 List / Search / Filter Invoices

**GET `/api/v1/invoices`**

Query:

| Param | Type | Default | Description |
|---|---|---|---|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Max 100 |
| `sort` | string | `invoiceDate,desc` | Sort field |
| `search` | string | — | Matches invoiceNumber / customerName / orderNumber |
| `status` | string | — | `DRAFT`, `ISSUED`, `PARTIALLY_PAID`, `PAID`, `CANCELLED` |
| `customerId` | long | — | Filter by customer |
| `dateFrom` | date | — | `invoiceDate >= dateFrom` |
| `dateTo` | date | — | `invoiceDate <= dateTo` |

Response `200 OK`:

```json
{
  "success": true,
  "message": "Invoices retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "invoiceNumber": "INV-100001",
        "customerId": 1,
        "customerName": "Apollo Healthcare Centre",
        "orderNumber": null,
        "currencyCode": "INR",
        "invoiceDate": "2026-12-20",
        "dueDate": "2026-12-30",
        "status": "DRAFT",
        "grandTotal": 472.50,
        "amountPaid": 0,
        "balanceDue": 472.50
      }
    ],
    "page": 0, "size": 20, "totalElements": 1, "totalPages": 1,
    "first": true, "last": true
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.6 Update Draft Invoice

**PUT `/api/v1/invoices/{id}`**

Only allowed while status is `DRAFT`. Same body as create (excluding `customerName` snapshot? we still accept it to refresh).

Behaviour:
- If status ≠ DRAFT → `409 Cannot modify invoice in status X`.
- Recompute line/totals, `balance_due = grand_total - amount_paid`.
- Replace items.

Response `200 OK` with updated detail.

---

### 3.7 Change Invoice Status

**PATCH `/api/v1/invoices/{id}/status`**

Request:

```json
{ "status": "ISSUED", "remarks": "Issued to customer", "changedBy": 1 }
```

Allowed transitions:

| From | To |
|---|---|
| DRAFT | ISSUED, CANCELLED |
| ISSUED | CANCELLED |
| PARTIALLY_PAID | — (only via payments → PAID) |
| PAID | — |
| CANCELLED | — |

- `CANCELLED` forbidden if `amount_paid > 0` (`422 Cannot cancel invoice with recorded payments`).
- `PAID`/`PARTIALLY_PAID` set only via payment recording.

Every change writes `invoice_status_history`.

Response `200 OK` with updated detail.

---

### 3.8 Record Payment

**POST `/api/v1/invoices/{id}/payments`**

Request:

```json
{
  "paymentDate": "2026-12-22",
  "amount": 200.00,
  "method": "UPI",
  "referenceNo": "TXN-001",
  "remarks": "First installment",
  "createdBy": 1
}
```

Validation:
- `paymentDate` required
- `amount` required, > 0
- `method` required, one of `CASH`, `BANK`, `CARD`, `UPI`, `CHEQUE`, `OTHER`
- `referenceNo` optional, max 50
- `remarks` optional, max 255

Behaviour:
1. Invoice must exist and status must be `ISSUED` or `PARTIALLY_PAID` → else `409 Cannot pay invoice in status X`.
2. `amount <= balance_due` → else `422 Payment exceeds balance due`.
3. Generate `paymentReceiptNumber` via `next_payment_receipt()` → `PAY-100001`.
4. Insert `invoice_payments` row.
5. Update invoice:
   - `amount_paid += amount`
   - `balance_due = grand_total - amount_paid`
   - if `balance_due == 0` → status = `PAID`
   - else if `amount_paid > 0` → status = `PARTIALLY_PAID`
6. Insert `invoice_status_history` when status changes.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Payment recorded successfully",
  "data": {
    "id": 1,
    "paymentReceiptNumber": "PAY-100001",
    "invoiceId": 1,
    "paymentDate": "2026-12-22",
    "amount": 200.00,
    "method": "UPI",
    "referenceNo": "TXN-001",
    "remarks": "First installment",
    "createdAt": "2026-12-22T11:00:00+05:30"
  },
  "timestamp": "2026-12-22T11:00:00+05:30"
}
```

---

### 3.9 List Payments

**GET `/api/v1/invoices/{id}/payments`**

Returns list of payment rows.

---

### 3.10 Status History

**GET `/api/v1/invoices/{id}/history`**

Returns status history.

---

### 3.11 Summary

**GET `/api/v1/invoices/summary`**

Response:

```json
{
  "success": true,
  "message": "Billing summary retrieved successfully",
  "data": {
    "totalInvoices": 12,
    "draft": 2,
    "issued": 4,
    "partiallyPaid": 3,
    "paid": 2,
    "cancelled": 1,
    "totalAmount": 150000.00,
    "totalPaid": 95000.00,
    "totalOutstanding": 55000.00
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

## 4. Cross-Service Error Handling

| Case | Response |
|---|---|
| order-service unreachable | `503 Service Unavailable` — `order-service is unavailable` |
| order 404 | `404 Order not found: {id}` |
| order in DRAFT/CANCELLED | `409 Order must be confirmed before invoicing` |

---

## 5. Validation and Business Rules Summary

| Rule | Enforcement |
|---|---|
| Invoice only editable while DRAFT | Service → 409 |
| `ISSUED` → can receive payments | Service |
| `PARTIALLY_PAID`/`PAID` set only via payments | Service → 422 if manual |
| Cancellation forbidden after payment | Service → 422 |
| Payment cannot exceed balance due | Service → 422 |
| Totals recomputed server-side | Service |
| Every status change writes history | Service writes `invoice_status_history` |
| `invoice_number`, `payment_receipt_number` immutable & generated | DB unique + sequences |
| No hard delete | Status-only changes |
