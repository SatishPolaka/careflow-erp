import { orderAxiosClient } from "./orderAxiosClient";
import type {
  ApiResponse, PageResponse, OrderDetail, OrderListParams,
  OrderSummary, CreateOrderRequest, OrderSummaryCounts, OrderStatusHistory,
} from "../types/order";

export const ordersApi = {
  list: async (params: OrderListParams) => {
    const { data } = await orderAxiosClient.get<ApiResponse<PageResponse<OrderSummary>>>(
      "/api/v1/orders", { params }
    );
    return data.data;
  },
  getById: async (id: number) => {
    const { data } = await orderAxiosClient.get<ApiResponse<OrderDetail>>(`/api/v1/orders/${id}`);
    return data.data;
  },
  getByNumber: async (orderNumber: string) => {
    const { data } = await orderAxiosClient.get<ApiResponse<OrderDetail>>(`/api/v1/orders/number/${orderNumber}`);
    return data.data;
  },
  create: async (payload: CreateOrderRequest) => {
    const { data } = await orderAxiosClient.post<ApiResponse<OrderDetail>>("/api/v1/orders", payload);
    return data.data;
  },
  update: async (id: number, payload: CreateOrderRequest) => {
    const { data } = await orderAxiosClient.put<ApiResponse<OrderDetail>>(`/api/v1/orders/${id}`, payload);
    return data.data;
  },
  changeStatus: async (id: number, status: string, remarks?: string, changedBy?: number) => {
    const { data } = await orderAxiosClient.patch<ApiResponse<OrderDetail>>(
      `/api/v1/orders/${id}/status`, { status, remarks, changedBy }
    );
    return data.data;
  },
  history: async (id: number) => {
    const { data } = await orderAxiosClient.get<ApiResponse<OrderStatusHistory[]>>(`/api/v1/orders/${id}/history`);
    return data.data;
  },
  summary: async () => {
    const { data } = await orderAxiosClient.get<ApiResponse<OrderSummaryCounts>>("/api/v1/orders/summary");
    return data.data;
  },
};