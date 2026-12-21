export interface ContractItem {
  id: number;
  productId: number;
  productCode: string;
  productName: string;
  unitPrice: number;
  maxQuantity: number | null;
}

export interface ContractStatusHistory {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  remarks: string | null;
  changedAt: string;
  changedBy: number | null;
}

export interface ContractSummary {
  id: number;
  contractNumber: string;
  customerId: number;
  customerName: string;
  contractName: string;
  startDate: string;
  endDate: string;
  status: string;
  volumeDiscountPercentage: number;
  itemCount: number;
}

export interface ContractDetail {
  id: number;
  contractNumber: string;
  customerId: number;
  customerName: string;
  contractName: string;
  startDate: string;
  endDate: string;
  status: string;
  volumeDiscountPercentage: number;
  minOrderValue: number;
  paymentTerms: string | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
  items: ContractItem[];
  statusHistory: ContractStatusHistory[];
}

export interface ContractSummaryCounts {
  totalContracts: number;
  draft: number;
  active: number;
  expired: number;
  terminated: number;
  activeDiscountAvg: number;
}

export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string; }
export interface PageResponse<T> {
  content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean;
}

export interface ContractItemInput {
  productId: number;
  unitPrice: number;
  maxQuantity?: number;
}

export interface CreateContractRequest {
  customerId: number;
  customerName: string;
  contractName: string;
  startDate: string;
  endDate: string;
  volumeDiscountPercentage?: number;
  minOrderValue?: number;
  paymentTerms?: string;
  notes?: string;
  createdBy?: number;
  items?: ContractItemInput[];
}