# Product Management – REST API Contract

**Module:** Product Management
**Service:** `product-service`
**Port:** 8082
**Base Path:** `/api/v1`
**Version:** Step 3.6.4

## Conventions
Same envelope as Customer API: `{ success, message, data, timestamp }`.

## Endpoints

| # | Method | Path | Purpose |
|---|---|---|---|
| 1 | POST | /api/v1/products | Create product |
| 2 | GET | /api/v1/products/{id} | Get product by id |
| 3 | GET | /api/v1/products/code/{productCode} | Get by product code |
| 4 | GET | /api/v1/products | List / search / filter |
| 5 | PUT | /api/v1/products/{id} | Update product |
| 6 | PATCH | /api/v1/products/{id}/status | Change product status |
| 7 | GET | /api/v1/lookups/product-categories | Lookup categories |
| 8 | GET | /api/v1/lookups/units-of-measure | Lookup UoM |
| 9 | GET | /api/v1/lookups/currencies | Lookup currencies (cross-schema) |

### 1. POST /api/v1/products
Request:
```json
{
  "productName": "Surgical Face Mask N95",
  "categoryId": 4,
  "uomId": 2,
  "currencyId": 1,
  "sku": "SKU-N95-001",
  "manufacturer": "SafeMed",
  "brand": "SafeMed",
  "hsnCode": "63079090",
  "description": "N95 respirator mask",
  "listPrice": 45.00,
  "costPrice": 28.00,
  "taxPercentage": 5.00,
  "createdBy": 1
}