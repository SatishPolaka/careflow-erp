import { inventoryAxiosClient } from "./inventoryAxiosClient";
import type {
  ApiResponse, PageResponse, Warehouse, StockBalance, InventoryTransaction,
  InventorySummary, OpeningStockRequest, AdjustmentRequest,
  StockListParams, TransactionListParams,
} from "../types/inventory";

export const inventoryApi = {
  // Warehouses
  listWarehouses: async (activeOnly = true) => {
    const { data } = await inventoryAxiosClient.get<ApiResponse<Warehouse[]>>(
      "/api/v1/warehouses", { params: { activeOnly } }
    );
    return data.data;
  },
  createWarehouse: async (payload: Partial<Warehouse>) => {
    const { data } = await inventoryAxiosClient.post<ApiResponse<Warehouse>>("/api/v1/warehouses", payload);
    return data.data;
  },
  changeWarehouseStatus: async (id: number, isActive: boolean) => {
    const { data } = await inventoryAxiosClient.patch<ApiResponse<Warehouse>>(
      `/api/v1/warehouses/${id}/status`, { isActive }
    );
    return data.data;
  },

  // Stock
  listStock: async (params: StockListParams) => {
    const { data } = await inventoryAxiosClient.get<ApiResponse<PageResponse<StockBalance>>>(
      "/api/v1/inventory/stock", { params }
    );
    return data.data;
  },
  getStockRow: async (productId: number, warehouseId: number) => {
    const { data } = await inventoryAxiosClient.get<ApiResponse<StockBalance>>(
      `/api/v1/inventory/stock/${productId}/${warehouseId}`
    );
    return data.data;
  },
  recordOpening: async (payload: OpeningStockRequest) => {
    const { data } = await inventoryAxiosClient.post<ApiResponse<StockBalance>>(
      "/api/v1/inventory/stock/opening", payload
    );
    return data.data;
  },
  adjust: async (payload: AdjustmentRequest) => {
    const { data } = await inventoryAxiosClient.post<ApiResponse<StockBalance>>(
      "/api/v1/inventory/adjustments", payload
    );
    return data.data;
  },

  // Transactions
  listTransactions: async (params: TransactionListParams) => {
    const { data } = await inventoryAxiosClient.get<ApiResponse<PageResponse<InventoryTransaction>>>(
      "/api/v1/inventory/transactions", { params }
    );
    return data.data;
  },

  // Summary
  summary: async () => {
    const { data } = await inventoryAxiosClient.get<ApiResponse<InventorySummary>>("/api/v1/inventory/summary");
    return data.data;
  },
};