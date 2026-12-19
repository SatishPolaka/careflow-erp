export interface ProductCategory { id: number; categoryCode: string; categoryName: string; }
export interface UnitOfMeasure { id: number; uomCode: string; uomName: string; }
export interface Currency { id: number; currencyCode: string; currencyName: string; currencySymbol: string; decimalPlaces: number; }

export interface ProductSummary {
  id: number;
  productCode: string;
  productName: string;
  category: ProductCategory;
  uom: UnitOfMeasure;
  currency: Currency;
  sku: string | null;
  listPrice: number;
  productStatus: string;
}

export interface ProductDetail extends ProductSummary {
  manufacturer: string | null;
  brand: string | null;
  hsnCode: string | null;
  description: string | null;
  costPrice: number;
  taxPercentage: number;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string; }
export interface PageResponse<T> {
  content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean;
}

export interface CreateProductRequest {
  productName: string;
  categoryId: number;
  uomId: number;
  currencyId: number;
  sku?: string;
  manufacturer?: string;
  brand?: string;
  hsnCode?: string;
  description?: string;
  listPrice?: number;
  costPrice?: number;
  taxPercentage?: number;
}

export interface ProductListParams {
  page?: number; size?: number; sort?: string; search?: string;
  status?: string; categoryId?: number; uomId?: number;
}