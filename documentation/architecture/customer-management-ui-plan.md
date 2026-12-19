CareFlow ERP: Frontend UI Component Plan for Customer Dashboard

This is the **frontend design contract** for the Customer Management module (React + TypeScript). It defines screens, component tree, routing, state, validation, and API integration — before writing any code.

---

## 1. Frontend Technology Decisions

| Layer | Technology | Purpose |
|---|---|---|
| Framework | React 18 + TypeScript | UI |
| Build tool | Vite | Fast dev server and build |
| Routing | React Router v6 | Client-side routing |
| Server state | TanStack Query (React Query) | API data fetching, caching, mutations |
| Client state | Zustand (lightweight) | UI state (filters, sidebar, auth) |
| Forms | React Hook Form + Zod | Form handling and validation |
| HTTP client | Axios | API calls to gateway (`/api/v1`) |
| Styling | Tailwind CSS | Enterprise UI styling |
| UI components | shadcn/ui (Radix + Tailwind) | Accessible components (table, dialog, tabs, toast) |
| Tables | TanStack Table v8 | Paginated, sortable, filterable tables |
| Icons | Lucide React | Icons |
| Testing | Vitest + React Testing Library | Unit/component tests |
| E2E (later) | Playwright | End-to-end |

---

## 2. Folder Structure

```
frontend/
└── careflow-web/
    ├── src/
    │   ├── main.tsx
    │   ├── App.tsx
    │   ├── routes/
    │   │   └── router.tsx
    │   ├── api/
    │   │   ├── axiosClient.ts
    │   │   ├── customersApi.ts
    │   │   └── lookupsApi.ts
    │   ├── types/
    │   │   └── customer.ts
    │   ├── hooks/
    │   │   ├── useCustomers.ts
    │   │   ├── useCustomer.ts
    │   │   ├── useCreateCustomer.ts
    │   │   ├── useUpdateCustomer.ts
    │   │   ├── useContacts.ts
    │   │   ├── useAddresses.ts
    │   │   ├── useBranches.ts
    │   │   └── useLookups.ts
    │   ├── components/
    │   │   ├── common/
    │   │   │   ├── AppLayout.tsx
    │   │   │   ├── PageHeader.tsx
    │   │   │   ├── DataTable.tsx
    │   │   │   ├── StatusBadge.tsx
    │   │   │   ├── ConfirmDialog.tsx
    │   │   │   ├── FormField.tsx
    │   │   │   ├── EmptyState.tsx
    │   │   │   └── Loader.tsx
    │   │   └── customers/
    │   │       ├── CustomerSummaryCards.tsx
    │   │       ├── CustomerTable.tsx
    │   │       ├── CustomerFilters.tsx
    │   │       ├── CustomerForm.tsx
    │   │       ├── CustomerStatusDialog.tsx
    │   │       ├── ContactList.tsx
    │   │       ├── ContactFormDialog.tsx
    │   │       ├── AddressList.tsx
    │   │       ├── AddressFormDialog.tsx
    │   │       ├── BranchList.tsx
    │   │       └── BranchFormDialog.tsx
    │   ├── pages/
    │   │   └── customers/
    │   │       ├── CustomerListPage.tsx
    │   │       ├── CustomerCreatePage.tsx
    │   │       ├── CustomerDetailPage.tsx
    │   │       └── CustomerEditPage.tsx
    │   ├── lib/
    │   │   ├── validators/
    │   │   │   └── customerSchemas.ts
    │   │   └── formatters.ts
    │   └── styles/
    │       └── index.css
    ├── package.json
    ├── vite.config.ts
    ├── tsconfig.json
    ├── tailwind.config.js
    └── index.html
```

---

## 3. Routing Plan

| Route | Page | Purpose |
|---|---|---|
| `/` | Redirect → `/customers` | Default |
| `/customers` | `CustomerListPage` | Dashboard with summary cards + table |
| `/customers/new` | `CustomerCreatePage` | Create customer |
| `/customers/:id` | `CustomerDetailPage` | Customer detail with tabs |
| `/customers/:id/edit` | `CustomerEditPage` | Edit customer basic info |

---

## 4. Screen Designs

### 4.1 Customer Dashboard — `/customers`

**Layout:**
```
+--------------------------------------------------------------+
| AppLayout (Sidebar + Topbar)                                 |
+--------------------------------------------------------------+
| PageHeader: "Customer Management"          [+ Add Customer]  |
+--------------------------------------------------------------+
| Summary Cards Row:                                           |
| [ Total Customers ] [ Active ] [ Inactive ] [ Suspended ]    |
+--------------------------------------------------------------+
| CustomerFilters:                                             |
| [ Search... ] [ Status ▼ ] [ Type ▼ ] [ Currency ▼ ] [Reset] |
+--------------------------------------------------------------+
| CustomerTable:                                               |
| # | Customer # | Name | Type | Currency | Email | Status | ⋯ |
+--------------------------------------------------------------+
| Pagination: < 1 2 3 ... >   Rows per page: [20 ▼]            |
+--------------------------------------------------------------+
```

**Summary Cards:** derived from list API counts (or a dedicated summary endpoint later; for now we compute from list metadata or a simple `GET /api/v1/customers/summary` we can add in backend if needed — **noted as optional future endpoint**).

**Table Columns:**
- Customer Number (`CUST-100001`)
- Customer Name (clickable → detail)
- Customer Type (badge)
- Currency (code + symbol)
- Primary Email
- Primary Phone
- Account Status (colored badge: green ACTIVE, gray INACTIVE, amber SUSPENDED)
- Actions (⋯ menu: View, Edit, Change Status)

**Behaviours:**
- Search debounced 300ms → calls list API with `search`.
- Filters trigger refetch, reset page to 0.
- Sorting on Name, Customer Number, Status.
- Row action → navigate to detail.
- Empty state: "No customers found. Add your first customer."
- Loading skeleton while fetching.

---

### 4.2 Create Customer — `/customers/new`

**Form sections:**
1. **Basic Information** — Name*, Type*, Currency*, Registration Number, Tax ID
2. **Contact Information** — Email, Phone, Website
3. **Business Terms** — Payment Terms, Credit Limit

**Actions:** `[Cancel] [Save Customer]`

**Validation (Zod):**
- Name: required, 2–200
- Type: required
- Currency: required
- Email: valid if present
- Credit Limit: ≥ 0

On success → toast "Customer created" → navigate to `/customers/:id`.

---

### 4.3 Customer Detail — `/customers/:id`

**Header:** Customer Name + Customer Number + Status badge + `[Edit] [Change Status]`

**Summary panel:** Type, Currency, Email, Phone, Website, Payment Terms, Credit Limit, Created At, Updated At.

**Tabs:**
1. **Contacts** — table + `[+ Add Contact]`, row actions: Edit, Set Primary, Deactivate
2. **Addresses** — table (type, default flags) + `[+ Add Address]`, actions: Edit, Set Default Billing, Set Default Shipping, Deactivate
3. **Branches** — table + `[+ Add Branch]`, actions: Edit, Deactivate

**Dialogs:** ContactFormDialog, AddressFormDialog, BranchFormDialog (modal forms with validation).

---

### 4.4 Edit Customer — `/customers/:id/edit`

Reuses `CustomerForm` pre-filled with existing data. Customer Number shown read-only. Status not editable here (separate dialog).

---

## 5. Component Tree

```
App
└── AppLayout
    ├── Sidebar
    ├── Topbar (org name, base currency, user menu)
    └── Outlet
        ├── CustomerListPage
        │   ├── PageHeader
        │   ├── CustomerSummaryCards
        │   ├── CustomerFilters
        │   ├── CustomerTable
        │   └── Pagination
        ├── CustomerCreatePage
        │   └── CustomerForm
        ├── CustomerDetailPage
        │   ├── PageHeader
        │   ├── CustomerSummaryPanel
        │   ├── Tabs
        │   │   ├── ContactList → ContactFormDialog
        │   │   ├── AddressList → AddressFormDialog
        │   │   └── BranchList → BranchFormDialog
        │   └── CustomerStatusDialog
        └── CustomerEditPage
            └── CustomerForm
```

---

## 6. State Management Plan

| Data | Where stored | Why |
|---|---|---|
| Customer list, detail | TanStack Query cache | Server state, auto-refetch, caching |
| Lookups (types, currencies, settings) | TanStack Query cache, staleTime 10 min | Rarely change |
| Form state | React Hook Form | Local per-form |
| Filters/pagination | URL query params | Shareable/bookmarkable |
| UI state (sidebar, dialogs) | Zustand or local `useState` | Ephemeral |
| Auth token (later) | Zustand + memory (not localStorage) | Security |

---

## 7. API Integration Mapping

| UI Action | API Call |
|---|---|
| Load list | `GET /api/v1/customers?page&size&sort&search&status&customerTypeId&currencyId` |
| Load detail | `GET /api/v1/customers/{id}` |
| Create | `POST /api/v1/customers` |
| Update | `PUT /api/v1/customers/{id}` |
| Change status | `PATCH /api/v1/customers/{id}/status` |
| Contacts | `GET/POST/PUT/PATCH/DELETE /api/v1/customers/{id}/contacts/...` |
| Addresses | `GET/POST/PUT/PATCH/DELETE /api/v1/customers/{id}/addresses/...` |
| Branches | `GET/POST/PUT/DELETE /api/v1/customers/{id}/branches/...` |
| Lookups | `GET /api/v1/lookups/customer-types`, `/currencies`, `/system-settings` |

Axios base URL: `import.meta.env.VITE_API_BASE_URL` (default `http://localhost:8081`).

---

## 8. Error and Loading UX

- **Loading:** skeleton tables/cards, button spinners during mutations.
- **Validation errors (400):** field-level messages from `errors[]`.
- **404:** "Customer not found" page with back link.
- **422:** toast with business rule message.
- **409:** toast "Duplicate record".
- **Network error:** toast with retry.
- **Success:** toast notifications (shadcn `sonner`).

---

## 9. Accessibility & Responsive

- All inputs labelled; ARIA roles on tables/dialogs.
- Keyboard navigation for table rows and dialogs.
- Mobile: table collapses to cards; sidebar becomes drawer.

---

## 10. Testing Plan

- **Unit:** validators (Zod schemas), formatters.
- **Component:** CustomerForm validation, StatusBadge, DataTable.
- **Integration:** mock Axios (MSW) → list/detail/create flows.
- **E2E (later):** Playwright create-customer flow.

---
