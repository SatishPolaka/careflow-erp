# Purchasing Management – REST API Contract

**Module:** Purchasing Management  
**Service:** `purchasing-service`  
**Port:** 8085  
**Base Path:** `/api/v1`  
**Version:** Step 3.9.4  
**Depends on:** product-service (8082), inventory-service (8084)

---

## 1. Conventions

| Item | Decision |
|---|---|
| Base URL (local) | `http://localhost:8085` |
| API prefix | `/api/v1` |
| Content type | `application/json` |
| Date format | `YYYY-MM-DD` |
| Date/time format | ISO-8601 with timezone |
| Pagination | `?page=0&size=20&sort=orderDate,desc` |
| Cross-service calls | HTTP REST (product-service 8082, inventory-service 8084) |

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
    { "field": "items", "message": "must not be empty" }
  ],
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 OK | Read/update succeeded |
| 201 Created | Resource created |
| 400 Bad Request | Validation error |
| 404 Not Found | Supplier / PO / Product / Warehouse not found |
| 409 Conflict | Duplicate or invalid status transition |
| 422 Unprocessable Entity | Business rule violation |
| 503 Service Unavailable | Downstream service unavailable |

---

## 2. Endpoint Summary

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | GET | `/api/v1/suppliers` | List/search/filter suppliers |
| 2 | POST | `/api/v1/suppliers` | Create supplier |
| 3 | GET | `/api/v1/suppliers/{id}` | Get supplier by id |
| 4 | GET | `/api/v1/suppliers/number/{supplierNumber}` | Get by `SUP-100001` |
| 5 | PUT | `/api/v1/suppliers/{id}` | Update supplier |
| 6 | PATCH | `/api/v1/suppliers/{id}/status` | Activate / deactivate supplier |
| 7 | POST | `/api/v1/purchase-orders` | Create PO (DRAFT) |
| 8 | GET | `/api/v1/purchase-orders/{id}` | PO detail with items + history |
| 9 | GET | `/api/v1/purchase-orders/number/{poNumber}` | Get by `PO-100001` |
| 10 | GET | `/api/v1/purchase-orders` | List/search/filter POs |
| 11 | PUT | `/api/v1/purchase-orders/{id}` | Update draft PO |
| 12 | PATCH | `/api/v1/purchase-orders/{id}/status` | Change PO status |
| 13 | GET | `/api/v1/purchase-orders/{id}/history` | PO status history |
| 14 | POST | `/api/v1/purchase-orders/{id}/receipts` | Record goods receipt |
| 15 | GET | `/api/v1/purchase-orders/{id}/receipts` | List receipts for a PO |
| 16 | GET | `/api/v1/purchase-orders/summary` | Summary counts |

---

## 3. Endpoint Details

### 3.1 List Suppliers

**GET `/api/v1/suppliers`**

Query:
- `page`, `size`, `sort=supplierName,asc`
- `search` — name / supplierNumber / email
- `status` — `ACTIVE` | `INACTIVE`

Response `200 OK` with page of supplier summaries.

---

### 3.2 Create Supplier

**POST `/api/v1/suppliers`**

Request:

```json
{
  "supplierName": "MedLine Healthcare Supplies",
  "contactPerson": "Anil Kumar",
  "email": "anil@medline-example.com",
  "phone": "+91-9000000001",
  "addressLine1": "Plot 12, Industrial Area",
  "city": "Hyderabad",
  "state": "Telangana",
  "country": "India",
  "postalCode": "500001",
  "paymentTerms": "NET_30",
  "taxId": "GSTIN36AAAAA0001Z1"
}
```

Validation:
- `supplierName` required 2–200
- `email` valid email if present
- optional fields with max lengths

Behaviour:
- Backend generates `supplierNumber` via `next_supplier_number()` → `SUP-100004` (since seeds took 100001–100003).
- `status` = `ACTIVE`.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Supplier created successfully",
  "data": {
    "id": 4,
    "supplierNumber": "SUP-100004",
    "supplierName": "MedLine Healthcare Supplies",
    "contactPerson": "Anil Kumar",
    "email": "anil@medline-example.com",
    "phone": "+91-9000000001",
    "addressLine1": "Plot 12, Industrial Area",
    "city": "Hyderabad",
    "state": "Telangana",
    "country": "India",
    "postalCode": "500001",
    "paymentTerms": "NET_30",
    "taxId": "GSTIN36AAAAA0001Z1",
    "status": "ACTIVE",
    "createdAt": "2026-12-20T10:30:00+05:30",
    "updatedAt": "2026-12-20T10:30:00+05:30"
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.3 Get Supplier by ID

**GET `/api/v1/suppliers/{id}`** — full supplier object. `404` if not found.

### 3.4 Get Supplier by Number

**GET `/api/v1/suppliers/number/{supplierNumber}`** — e.g. `SUP-100001`.

### 3.5 Update Supplier

**PUT `/api/v1/suppliers/{id}`** — same editable fields as create; `supplierNumber` immutable; `status` changed only via 3.6.

### 3.6 Change Supplier Status

**PATCH `/api/v1/suppliers/{id}/status`**

Body:
```json
{ "status": "INACTIVE" }
```
Allowed: `ACTIVE`, `INACTIVE`.

---

### 3.7 Create Purchase Order

**POST `/api/v1/purchase-orders`**

Request:

```json
{
  "supplierId": 1,
  "orderDate": "2026-12-20",
  "expectedDeliveryDate": "2026-12-27",
  "notes": "Monthly restock",
  "createdBy": 1,
  "items": [
    { "productId": 1, "quantityOrdered": 100, "unitCost": 28.00 },
    { "productId": 2, "quantityOrdered": 50, "unitCost": 150.00 }
  ]
}
```

Validation:
- `supplierId` required, positive
- `orderDate` required
- `expectedDeliveryDate` optional; if present, `>= orderDate`
- `items` required, at least one; `quantityOrdered >= 1`; `unitCost >= 0`
- `unitCost` optional — if omitted, defaults to product-service `costPrice`

Behaviour:
1. Fetch supplier via `GET` (local DB).
   - If 404 → `404 Supplier not found`.
   - If `status = INACTIVE` → `422 Supplier is not active`.
2. For each item, call `GET http://localhost:8082/api/v1/products/{productId}`.
   - If 404 → `404 Product not found`.
   - If status is `INACTIVE` or `DISCONTINUED` → `422 Product is not active`.
3. Snapshot `productCode`, `productName`, `uomCode`, `taxPercentage`.
4. `unitCost` = request value if provided, else product `costPrice`.
5. Compute per line:
   - `line_subtotal = quantityOrdered * unitCost`
   - `line_tax = line_subtotal * taxPercentage / 100`
   - `line_total = line_subtotal + line_tax`
6. Compute PO totals: `subtotal`, `tax_total`, `grand_total`.
7. Generate `poNumber` via `next_po_number()` → `PO-100001`.
8. Set `status = DRAFT`.
9. Insert `po_status_history` row: `fromStatus = null`, `toStatus = DRAFT`, `remarks = "PO created"`.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Purchase order created successfully",
  "data": {
    "id": 1,
    "poNumber": "PO-100001",
    "supplierId": 1,
    "supplierName": "MedLine Healthcare Supplies",
    "currencyCode": "INR",
    "orderDate": "2026-12-20",
    "expectedDeliveryDate": "2026-12-27",
    "status": "DRAFT",
    "subtotal": 10300.00,
    "taxTotal": 515.00,
    "grandTotal": 10815.00,
    "notes": "Monthly restock",
    "createdAt": "2026-12-20T10:30:00+05:30",
    "updatedAt": "2026-12-20T10:30:00+05:30",
    "items": [
      {
        "id": 1,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "uomCode": "BOX",
        "quantityOrdered": 100,
        "quantityReceived": 0,
        "unitCost": 28.00,
        "taxPercentage": 5.00,
        "lineSubtotal": 2800.00,
        "lineTax": 140.00,
        "lineTotal": 2940.00
      }
    ],
    "statusHistory": [
      { "id": 1, "fromStatus": null, "toStatus": "DRAFT", "remarks": "PO created" }
    ]
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

### 3.8 Get PO by ID

**GET `/api/v1/purchase-orders/{id}`** — detail with items + statusHistory.

### 3.9 Get PO by Number

**GET `/api/v1/purchase-orders/number/{poNumber}`** — e.g. `PO-100001`.

### 3.10 List POs

**GET `/api/v1/purchase-orders`**

Query:
- `page`, `size`, `sort=orderDate,desc`
- `search` — poNumber / supplierName
- `status` — one of the 6 statuses
- `supplierId`
- `dateFrom`, `dateTo` (YYYY-MM-DD)

Response `200 OK` with page of PO summaries:

```json
{
  "success": true,
  "message": "Purchase orders retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "poNumber": "PO-100001",
        "supplierId": 1,
        "supplierName": "MedLine Healthcare Supplies",
        "currencyCode": "INR",
        "orderDate": "2026-12-20",
        "status": "DRAFT",
        "grandTotal": 10815.00,
        "itemCount": 2
      }
    ],
    "page": 0, "size": 20, "totalElements": 1, "totalPages": 1,
    "first": true, "last": true
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

### 3.11 Update Draft PO

**PUT `/api/v1/purchase-orders/{id}`**

Only allowed while status is `DRAFT`. Same body as create.

Behaviour:
- If status ≠ DRAFT → `409 Cannot modify PO in status {X}`.
- Re-validate supplier + products (same as create).
- Replace all `purchase_order_items` rows.
- Recompute totals.
- No `po_status_history` row added (status unchanged).

Errors: `400`, `404`, `409`, `422`.

### 3.12 Change PO Status

**PATCH `/api/v1/purchase-orders/{id}/status`**

Request:

```json
{ "status": "APPROVED", "remarks": "Approved by manager", "changedBy": 1 }
```

Allowed transitions:

| From | To |
|---|---|
| DRAFT | APPROVED, CANCELLED |
| APPROVED | ORDERED, CANCELLED |
| ORDERED | CANCELLED, PARTIALLY_RECEIVED (by receipt), RECEIVED (by receipt) |
| PARTIALLY_RECEIVED | RECEIVED (by receipt) |
| RECEIVED | — |
| CANCELLED | — |

**Important:**
- `PARTIALLY_RECEIVED` and `RECEIVED` are **only set automatically** by goods-receipt processing. Manual status change to these is rejected with `422 Received statuses are set automatically via goods receipts`.
- The transitions `DRAFT → APPROVED`, `APPROVED → ORDERED`, `* → CANCELLED` are triggered manually via this endpoint.
- `CANCELLED` is forbidden once any goods have been received (`422 Cannot cancel PO after goods receipt`).

Every successful change writes one `po_status_history` row.

Response `200 OK` with updated detail.

### 3.13 PO Status History

**GET `/api/v1/purchase-orders/{id}/history`** — ordered list of status changes.

---

### 3.14 Record Goods Receipt

**POST `/api/v1/purchase-orders/{id}/receipts`**

Request:

```json
{
  "warehouseId": 1,
  "receivedDate": "2026-12-25",
  "remarks": "First delivery",
  "createdBy": 1,
  "items": [
    { "purchaseOrderItemId": 1, "quantityReceived": 40 },
    { "purchaseOrderItemId": 2, "quantityReceived": 50 }
  ]
}
```

Validation:
- `warehouseId` required, positive
- `receivedDate` required
- `items` required, at least one; `quantityReceived >= 1`

Behaviour:
1. PO exists and status is `ORDERED` or `PARTIALLY_RECEIVED` → else `409 Cannot receive goods for PO in status {X}`.
2. Warehouse validated via `GET http://localhost:8084/api/v1/warehouses/{warehouseId}`:
   - 404 → `404 Warehouse not found`
   - inactive → `422 Warehouse is not active`
3. For each receipt line:
   - `purchaseOrderItemId` must belong to this PO → else `404`.
   - `quantityReceived + item.quantityReceived <= item.quantityOrdered` → else `422 Receive exceeds ordered quantity for {productCode}`.
4. For each receipt line, call inventory-service:
   - First call `GET http://localhost:8084/api/v1/inventory/stock/{productId}/{warehouseId}`.
   - If 200 → call `POST /api/v1/inventory/adjustments` with `{ productId, warehouseId, delta: +qtyReceived, remarks: "GR-xxx", createdBy }`.
   - If 404 → call `POST /api/v1/inventory/stock/opening` with `{ productId, warehouseId, quantity: qtyReceived, reorderLevel: 0, remarks: "GR-xxx", createdBy }`.
   - If inventory-service returns 503 → abort the whole receipt (`503 inventory-service is unavailable`).
5. Insert `goods_receipts` + `goods_receipt_items` rows.
   - Generate `grNumber` via `next_gr_number()` → `GR-100001`.
   - Snapshot `poNumber`, `warehouseCode`.
6. Update each PO line: `quantity_received += qty`.
7. Recompute PO status:
   - If all lines are fully received → `RECEIVED`, add status history row.
   - Else → `PARTIALLY_RECEIVED`, add status history row (only if previous status wasn't `PARTIALLY_RECEIVED`; if already partial, do not add a new history row unless status changed).

Response `201 Created`:

```json
{
  "success": true,
  "message": "Goods receipt recorded successfully",
  "data": {
    "id": 1,
    "grNumber": "GR-100001",
    "purchaseOrderId": 1,
    "poNumber": "PO-100001",
    "warehouseId": 1,
    "warehouseCode": "WH-001",
    "receivedDate": "2026-12-25",
    "remarks": "First delivery",
    "createdAt": "2026-12-25T10:30:00+05:30",
    "items": [
      {
        "id": 1,
        "purchaseOrderItemId": 1,
        "productId": 1,
        "productCode": "PROD-100001",
        "productName": "N95 Face Mask",
        "quantityReceived": 40
      }
    ]
  },
  "timestamp": "2026-12-25T10:30:00+05:30"
}
```

### 3.15 List Goods Receipts for a PO

**GET `/api/v1/purchase-orders/{id}/receipts`**

Returns list of GRs (headers + items) for the PO.

---

### 3.16 PO Summary

**GET `/api/v1/purchase-orders/summary`**

Response:

```json
{
  "success": true,
  "message": "PO summary retrieved successfully",
  "data": {
    "total": 12,
    "draft": 3,
    "approved": 2,
    "ordered": 4,
    "partiallyReceived": 1,
    "received": 1,
    "cancelled": 1,
    "supplierCount": 3
  },
  "timestamp": "2026-12-20T10:30:00+05:30"
}
```

---

## 4. Cross-Service Error Handling

| Case | Response |
|---|---|
| product-service unreachable | `503 Service Unavailable` — `product-service is unavailable` |
| inventory-service unreachable | `503 Service Unavailable` — `inventory-service is unavailable` |
| product 404 | `404 Product not found: {id}` |
| product INACTIVE/DISCONTINUED | `422 Product is not active: {id}` |
| warehouse 404 | `404 Warehouse not found: {id}` |
| warehouse inactive | `422 Warehouse is not active: {id}` |
| inventory-service returns 4xx/5xx mid-receipt | abort receipt transaction → same error status forwarded |

---

## 5. Validation and Business Rules Summary

| Rule | Enforcement |
|---|---|
| Supplier exists and active on PO create | Service check |
| Products exist and active on PO create | Service calls product-service |
| PO only editable while DRAFT | Service → 409 |
| Manual status transitions limited to table 3.12 | Service → 409 |
| `PARTIALLY_RECEIVED` / `RECEIVED` set only by goods receipt | Service → 422 if manual attempt |
| Cannot cancel PO after any goods receipt | Service → 422 |
| Cannot receive more than ordered per line | Service → 422 |
| Goods receipt updates inventory-service stock | Service calls inventory-service (`adjustments` or `opening`) |
| Every PO status change writes history row | Service writes `po_status_history` |
| `po_number`, `supplier_number`, `gr_number` immutable & generated | DB unique + sequence function |
| No hard delete | Status-only changes |
