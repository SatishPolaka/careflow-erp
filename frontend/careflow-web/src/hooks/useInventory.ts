import { useQuery } from "@tanstack/react-query";
import { inventoryApi } from "../api/inventoryApi";
import type { StockListParams, TransactionListParams } from "../types/inventory";

export function useInventorySummary() {
  return useQuery({ queryKey: ["inventorySummary"], queryFn: inventoryApi.summary });
}

export function useStock(params: StockListParams) {
  return useQuery({ queryKey: ["inventoryStock", params], queryFn: () => inventoryApi.listStock(params) });
}

export function useTransactions(params: TransactionListParams) {
  return useQuery({ queryKey: ["inventoryTransactions", params], queryFn: () => inventoryApi.listTransactions(params) });
}

export function useWarehouses(activeOnly = true) {
  return useQuery({ queryKey: ["warehouses", activeOnly], queryFn: () => inventoryApi.listWarehouses(activeOnly), staleTime: 600_000 });
}