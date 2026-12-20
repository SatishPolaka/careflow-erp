export interface Supplier {
  id: number;
  supplierNumber: string;
  supplierName: string;
  contactPerson: string | null;
  email: string | null;
  phone: string | null;
  addressLine1: string | null;
  city: string | null;
  state: string | null;
  country: string | null;
  postalCode: string | null;
  paymentTerms: string | null;
  taxId: string | null;
  status: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface SupplierSummary {
  id: number;
  supplierNumber: string;
  supplierName: string;
  email: string | null;
  phone: string | null;
  status: string;
}

export interface PoItem {
  id: number;
  productId: number;
  productCode: string;
  productName: string;
  uomCode: string | null;
  quantityOrdered: number;
  quantityReceived: number;
  unitCost: number;
  taxPercentage: number;
  lineSubtotal: number;
  lineTax: number;
  lineTotal: number;
}

export interface PoStatusHistory {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  remarks: string | null;
  changedAt: string;
  changedBy: number | null;
}

export interface PoSummary {
  id: number;
  poNumber: string;
  supplierId: number;
  supplierName: string;
  currencyCode: string;
  orderDate: string;
  status: string;
  grandTotal: number;
  itemCount: number;
}

export interface PoDetail {
  id: number;
  poNumber: string;
  supplierId: number;
  supplierName: string;
  currencyCode: string;
  orderDate: string;
  expectedDeliveryDate: string | null;
  status: string;
  subtotal: number;
  taxTotal: number;
  grandTotal: number;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
  items: PoItem[];
  statusHistory: PoStatusHistory[];
}

export interface ReceiptItem {
  id: number;
  purchaseOrderItemId: number;
  productId: number;
  productCode: string;
  productName: string;
  quantityReceived: number;
}

export interface Receipt {
  id: number;
  grNumber: string;
  purchaseOrderId: number;
  poNumber: string;
  warehouseId: number;
  warehouseCode: string;
  receivedDate: string;
  remarks: string | null;
  createdAt: string;
  items: ReceiptItem[];
}

export interface PoSummaryCounts {
  total: number;
  draft: number;
  approved: number;
  ordered: number;
  partiallyReceived: number;
  received: number;
  cancelled: number;
  supplierCount: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface SupplierRequest {
  supplierName: string;
  contactPerson?: string;
  email?: string;
  phone?: string;
  addressLine1?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  paymentTerms?: string;
  taxId?: string;
}

export interface PoItemInput {
  productId: number;
  quantityOrdered: number;
  unitCost?: number;
}

export interface CreatePoRequest {
  supplierId: number;
  orderDate: string;
  expectedDeliveryDate?: string;
  notes?: string;
  createdBy?: number;
  items: PoItemInput[];
}

export interface ReceiptItemInput {
  purchaseOrderItemId: number;
  quantityReceived: number;
}

export interface CreateReceiptRequest {
  warehouseId: number;
  receivedDate: string;
  remarks?: string;
  createdBy?: number;
  items: ReceiptItemInput[];
}