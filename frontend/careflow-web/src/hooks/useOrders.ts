import { useQuery } from "@tanstack/react-query";
import { ordersApi } from "../api/ordersApi";
import type { OrderListParams } from "../types/order";

export function useOrders(params: OrderListParams) {
  return useQuery({ queryKey: ["orders", params], queryFn: () => ordersApi.list(params) });
}

export function useOrderSummary() {
  return useQuery({ queryKey: ["orderSummary"], queryFn: ordersApi.summary });
}