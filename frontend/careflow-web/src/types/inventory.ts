export interface Warehouse {
  id: number;
  warehouseCode: string;
  warehouseName: string;
  city: string | null;
  state: string | null;
  country: string | null;
  isActive: boolean;
}

export interface WarehouseBrief {
  id: number;
  warehouseCode: string;
  warehouseName: string;
}

export interface StockBalance {
  id: number;
  productId: number;
  productCode: string;
  productName: string;
  uomCode: string | null;
  warehouse: WarehouseBrief;
  quantityOnHand: number;
  reorderLevel: number;
  lowStock: boolean;
  updatedAt: string;
}

export interface InventoryTransaction {
  id: number;
  productId: number;
  productCode: string;
  productName: string;
  warehouseId: number;
  warehouseCode: string;
  transactionType: string;
  quantityDelta: number;
  quantityAfter: number;
  referenceType: string | null;
  referenceId: string | null;
  remarks: string | null;
  createdAt: string;
  createdBy: number | null;
}

export interface InventorySummary {
  totalStockRows: number;
  totalQuantity: number;
  lowStockCount: number;
  warehouseCount: number;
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

export interface OpeningStockRequest {
  productId: number;
  warehouseId: number;
  quantity: number;
  reorderLevel?: number;
  remarks?: string;
  createdBy?: number;
}

export interface AdjustmentRequest {
  productId: number;
  warehouseId: number;
  delta: number;
  remarks?: string;
  createdBy?: number;
}

export interface StockListParams {
  page?: number;
  size?: number;
  sort?: string;
  search?: string;
  warehouseId?: number;
  lowStockOnly?: boolean;
}

export interface TransactionListParams {
  page?: number;
  size?: number;
  sort?: string;
  productId?: number;
  warehouseId?: number;
  transactionType?: string;
}