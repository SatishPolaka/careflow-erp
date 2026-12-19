import { useQuery } from "@tanstack/react-query";
import { ordersApi } from "../api/ordersApi";

export function useOrder(id?: number) {
  return useQuery({ queryKey: ["order", id], queryFn: () => ordersApi.getById(id!), enabled: !!id });
}