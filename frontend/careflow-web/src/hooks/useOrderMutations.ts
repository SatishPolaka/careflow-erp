import { useMutation, useQueryClient } from "@tanstack/react-query";
import { ordersApi } from "../api/ordersApi";
import type { CreateOrderRequest } from "../types/order";

export function useCreateOrder() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateOrderRequest) => ordersApi.create(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["orders"] });
      qc.invalidateQueries({ queryKey: ["orderSummary"] });
    },
  });
}

export function useUpdateOrder(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateOrderRequest) => ordersApi.update(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["orders"] });
      qc.invalidateQueries({ queryKey: ["order", id] });
    },
  });
}

export function useChangeOrderStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ status, remarks, changedBy }: { status: string; remarks?: string; changedBy?: number }) =>
      ordersApi.changeStatus(id, status, remarks, changedBy),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["orders"] });
      qc.invalidateQueries({ queryKey: ["order", id] });
      qc.invalidateQueries({ queryKey: ["orderSummary"] });
    },
  });
}