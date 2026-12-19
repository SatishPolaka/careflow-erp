export interface OrderItem {
  id: number;
  productId: number;
  productCode: string;
  productName: string;
  uomCode: string | null;
  quantity: number;
  unitPrice: number;
  taxPercentage: number;
  discountPercentage: number;
  lineSubtotal: number;
  lineDiscount: number;
  lineTax: number;
  lineTotal: number;
}

export interface OrderStatusHistory {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  remarks: string | null;
  changedAt: string;
  changedBy: number | null;
}

export interface OrderSummary {
  id: number;
  orderNumber: string;
  customerId: number;
  customerName: string;
  currencyCode: string;
  orderDate: string;
  status: string;
  grandTotal: number;
  itemCount: number;
}

export interface OrderDetail extends Omit<OrderSummary, "itemCount"> {
  currencyId: number;
  expectedDeliveryDate: string | null;
  subtotal: number;
  taxTotal: number;
  discountTotal: number;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
  items: OrderItem[];
  statusHistory: OrderStatusHistory[];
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

export interface OrderSummaryCounts {
  total: number;
  draft: number;
  confirmed: number;
  processing: number;
  shipped: number;
  delivered: number;
  cancelled: number;
}

export interface CreateOrderItemInput {
  productId: number;
  quantity: number;
  discountPercentage?: number;
}

export interface CreateOrderRequest {
  customerId: number;
  orderDate: string;
  expectedDeliveryDate?: string;
  notes?: string;
  createdBy?: number;
  items: CreateOrderItemInput[];
}

export interface OrderListParams {
  page?: number;
  size?: number;
  sort?: string;
  search?: string;
  status?: string;
  customerId?: number;
  dateFrom?: string;
  dateTo?: string;
}