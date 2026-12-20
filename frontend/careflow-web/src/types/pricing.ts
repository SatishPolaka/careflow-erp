export interface PriceBook {
  id: number;
  bookCode: string;
  bookName: string;
  description: string | null;
  isDefault: boolean;
  isActive: boolean;
}

export interface PriceRule {
  id: number;
  ruleCode: string;
  priceBookId: number;
  priceBookCode: string;
  productId: number;
  productCode: string;
  productName: string;
  customerId: number | null;
  unitPrice: number;
  discountPercentage: number;
  effectiveFrom: string;
  effectiveTo: string | null;
  isActive: boolean;
}

export interface PriceHistory {
  id: number;
  priceRuleId: number;
  oldUnitPrice: number | null;
  newUnitPrice: number | null;
  oldDiscount: number | null;
  newDiscount: number | null;
  reason: string | null;
  changedAt: string;
  changedBy: number | null;
}

export interface ResolvedPrice {
  productId: number;
  productCode: string;
  productName: string;
  customerId: number | null;
  effectiveOn: string;
  ruleId: number;
  ruleCode: string;
  priceBookCode: string;
  unitPrice: number;
  discountPercentage: number;
  netPrice: number;
}

export interface PricingSummaryCounts {
  priceBookCount: number;
  activeRuleCount: number;
  customerSpecificRuleCount: number;
  defaultBookCode: string | null;
}

export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string; }
export interface PageResponse<T> {
  content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean;
}

export interface PriceRuleRequest {
  priceBookId: number;
  productId: number;
  customerId?: number | null;
  unitPrice: number;
  discountPercentage?: number;
  effectiveFrom: string;
  effectiveTo?: string | null;
  changedBy?: number;
}