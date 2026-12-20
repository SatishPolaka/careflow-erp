import { useMutation, useQueryClient } from "@tanstack/react-query";
import { inventoryApi } from "../api/inventoryApi";
import type { OpeningStockRequest, AdjustmentRequest, Warehouse } from "../types/inventory";

export function useCreateWarehouse() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: Partial<Warehouse>) => inventoryApi.createWarehouse(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["warehouses"] }),
  });
}

export function useRecordOpening() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: OpeningStockRequest) => inventoryApi.recordOpening(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["inventoryStock"] });
      qc.invalidateQueries({ queryKey: ["inventoryTransactions"] });
      qc.invalidateQueries({ queryKey: ["inventorySummary"] });
    },
  });
}

export function useAdjustStock() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: AdjustmentRequest) => inventoryApi.adjust(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["inventoryStock"] });
      qc.invalidateQueries({ queryKey: ["inventoryTransactions"] });
      qc.invalidateQueries({ queryKey: ["inventorySummary"] });
    },
  });
}