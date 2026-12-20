import { purchasingAxiosClient } from "./purchasingAxiosClient";
import type {
  ApiResponse, PageResponse, Supplier, SupplierSummary, PoSummary, PoDetail,
  Receipt, PoSummaryCounts, SupplierRequest, CreatePoRequest, CreateReceiptRequest,
} from "../types/purchasing";

export const purchasingApi = {
  // Suppliers
  listSuppliers: async (params: { search?: string; status?: string; page?: number; size?: number; sort?: string }) => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<PageResponse<SupplierSummary>>>(
      "/api/v1/suppliers", { params }
    );
    return data.data;
  },
  getSupplier: async (id: number) => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<Supplier>>(`/api/v1/suppliers/${id}`);
    return data.data;
  },
  createSupplier: async (payload: SupplierRequest) => {
    const { data } = await purchasingAxiosClient.post<ApiResponse<Supplier>>("/api/v1/suppliers", payload);
    return data.data;
  },
  changeSupplierStatus: async (id: number, status: string) => {
    const { data } = await purchasingAxiosClient.patch<ApiResponse<Supplier>>(
      `/api/v1/suppliers/${id}/status`, { status }
    );
    return data.data;
  },

  // Purchase Orders
  listPos: async (params: { search?: string; status?: string; supplierId?: number; page?: number; size?: number; sort?: string }) => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<PageResponse<PoSummary>>>(
      "/api/v1/purchase-orders", { params }
    );
    return data.data;
  },
  getPo: async (id: number) => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<PoDetail>>(`/api/v1/purchase-orders/${id}`);
    return data.data;
  },
  createPo: async (payload: CreatePoRequest) => {
    const { data } = await purchasingAxiosClient.post<ApiResponse<PoDetail>>("/api/v1/purchase-orders", payload);
    return data.data;
  },
  changePoStatus: async (id: number, status: string, remarks?: string, changedBy?: number) => {
    const { data } = await purchasingAxiosClient.patch<ApiResponse<PoDetail>>(
      `/api/v1/purchase-orders/${id}/status`, { status, remarks, changedBy }
    );
    return data.data;
  },
  recordReceipt: async (poId: number, payload: CreateReceiptRequest) => {
    const { data } = await purchasingAxiosClient.post<ApiResponse<Receipt>>(
      `/api/v1/purchase-orders/${poId}/receipts`, payload
    );
    return data.data;
  },
  listReceipts: async (poId: number) => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<Receipt[]>>(
      `/api/v1/purchase-orders/${poId}/receipts`
    );
    return data.data;
  },
  poSummary: async () => {
    const { data } = await purchasingAxiosClient.get<ApiResponse<PoSummaryCounts>>(
      "/api/v1/purchase-orders/summary"
    );
    return data.data;
  },
};