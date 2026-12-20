import { billingAxiosClient } from "./billingAxiosClient";
import type {
  ApiResponse, PageResponse, InvoiceSummary, InvoiceDetail, Payment,
  BillingSummaryCounts, CreateInvoiceRequest, CreateFromOrderRequest, PaymentRequest,
} from "../types/billing";

export const billingApi = {
  list: async (params: { search?: string; status?: string; customerId?: number; page?: number; size?: number; sort?: string }) => {
    const { data } = await billingAxiosClient.get<ApiResponse<PageResponse<InvoiceSummary>>>(
      "/api/v1/invoices", { params }
    );
    return data.data;
  },
  getById: async (id: number) => {
    const { data } = await billingAxiosClient.get<ApiResponse<InvoiceDetail>>(`/api/v1/invoices/${id}`);
    return data.data;
  },
  create: async (payload: CreateInvoiceRequest) => {
    const { data } = await billingAxiosClient.post<ApiResponse<InvoiceDetail>>("/api/v1/invoices", payload);
    return data.data;
  },
  createFromOrder: async (orderId: number, payload: CreateFromOrderRequest) => {
    const { data } = await billingAxiosClient.post<ApiResponse<InvoiceDetail>>(
      `/api/v1/invoices/from-order/${orderId}`, payload
    );
    return data.data;
  },
  changeStatus: async (id: number, status: string, remarks?: string, changedBy?: number) => {
    const { data } = await billingAxiosClient.patch<ApiResponse<InvoiceDetail>>(
      `/api/v1/invoices/${id}/status`, { status, remarks, changedBy }
    );
    return data.data;
  },
  recordPayment: async (id: number, payload: PaymentRequest) => {
    const { data } = await billingAxiosClient.post<ApiResponse<Payment>>(
      `/api/v1/invoices/${id}/payments`, payload
    );
    return data.data;
  },
  summary: async () => {
    const { data } = await billingAxiosClient.get<ApiResponse<BillingSummaryCounts>>("/api/v1/invoices/summary");
    return data.data;
  },
};