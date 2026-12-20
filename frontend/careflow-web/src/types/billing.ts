export interface InvoiceItem {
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

export interface Payment {
  id: number;
  paymentReceiptNumber: string;
  invoiceId: number;
  paymentDate: string;
  amount: number;
  method: string;
  referenceNo: string | null;
  remarks: string | null;
  createdAt: string;
  createdBy: number | null;
}

export interface InvoiceStatusHistory {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  remarks: string | null;
  changedAt: string;
  changedBy: number | null;
}

export interface InvoiceSummary {
  id: number;
  invoiceNumber: string;
  customerId: number;
  customerName: string;
  orderNumber: string | null;
  currencyCode: string;
  invoiceDate: string;
  dueDate: string | null;
  status: string;
  grandTotal: number;
  amountPaid: number;
  balanceDue: number;
}

export interface InvoiceDetail extends InvoiceSummary {
  orderId: number | null;
  subtotal: number;
  taxTotal: number;
  discountTotal: number;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
  items: InvoiceItem[];
  payments: Payment[];
  statusHistory: InvoiceStatusHistory[];
}

export interface BillingSummaryCounts {
  totalInvoices: number;
  draft: number;
  issued: number;
  partiallyPaid: number;
  paid: number;
  cancelled: number;
  totalAmount: number;
  totalPaid: number;
  totalOutstanding: number;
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

export interface InvoiceItemInput {
  productId: number;
  productCode: string;
  productName: string;
  uomCode?: string;
  quantity: number;
  unitPrice: number;
  taxPercentage?: number;
  discountPercentage?: number;
}

export interface CreateInvoiceRequest {
  customerId: number;
  customerName: string;
  orderId?: number;
  orderNumber?: string;
  invoiceDate: string;
  dueDate?: string;
  notes?: string;
  createdBy?: number;
  items: InvoiceItemInput[];
}

export interface CreateFromOrderRequest {
  invoiceDate: string;
  dueDate?: string;
  notes?: string;
  createdBy?: number;
}

export interface PaymentRequest {
  paymentDate: string;
  amount: number;
  method: string;
  referenceNo?: string;
  remarks?: string;
  createdBy?: number;
}