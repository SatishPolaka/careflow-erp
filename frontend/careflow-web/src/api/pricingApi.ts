import { pricingAxiosClient } from "./pricingAxiosClient";
import type {
  ApiResponse, PageResponse, PriceBook, PriceRule, PriceHistory,
  ResolvedPrice, PricingSummaryCounts, PriceRuleRequest,
} from "../types/pricing";

export const pricingApi = {
  listBooks: async (activeOnly = true) => {
    const { data } = await pricingAxiosClient.get<ApiResponse<PriceBook[]>>(
      "/api/v1/price-books", { params: { activeOnly } }
    );
    return data.data;
  },
  createBook: async (payload: { bookName: string; description?: string; isDefault?: boolean }) => {
    const { data } = await pricingAxiosClient.post<ApiResponse<PriceBook>>("/api/v1/price-books", payload);
    return data.data;
  },
  changeBookStatus: async (id: number, isActive: boolean) => {
    const { data } = await pricingAxiosClient.patch<ApiResponse<PriceBook>>(
      `/api/v1/price-books/${id}/status`, { isActive }
    );
    return data.data;
  },

  listRules: async (params: { search?: string; priceBookId?: number; customerId?: number; activeOnly?: boolean; effectiveOn?: string; page?: number; size?: number; sort?: string }) => {
    const { data } = await pricingAxiosClient.get<ApiResponse<PageResponse<PriceRule>>>(
      "/api/v1/price-rules", { params }
    );
    return data.data;
  },
  getRule: async (id: number) => {
    const { data } = await pricingAxiosClient.get<ApiResponse<PriceRule>>(`/api/v1/price-rules/${id}`);
    return data.data;
  },
  createRule: async (payload: PriceRuleRequest) => {
    const { data } = await pricingAxiosClient.post<ApiResponse<PriceRule>>("/api/v1/price-rules", payload);
    return data.data;
  },
  updateRule: async (id: number, payload: PriceRuleRequest) => {
    const { data } = await pricingAxiosClient.put<ApiResponse<PriceRule>>(`/api/v1/price-rules/${id}`, payload);
    return data.data;
  },
  changeRuleStatus: async (id: number, isActive: boolean) => {
    const { data } = await pricingAxiosClient.patch<ApiResponse<PriceRule>>(
      `/api/v1/price-rules/${id}/status`, { isActive }
    );
    return data.data;
  },
  ruleHistory: async (id: number) => {
    const { data } = await pricingAxiosClient.get<ApiResponse<PriceHistory[]>>(`/api/v1/price-rules/${id}/history`);
    return data.data;
  },
  resolve: async (params: { productId: number; customerId?: number; date?: string }) => {
    const { data } = await pricingAxiosClient.get<ApiResponse<ResolvedPrice>>(
      "/api/v1/pricing/resolve", { params }
    );
    return data.data;
  },
  summary: async () => {
    const { data } = await pricingAxiosClient.get<ApiResponse<PricingSummaryCounts>>("/api/v1/pricing/summary");
    return data.data;
  },
};