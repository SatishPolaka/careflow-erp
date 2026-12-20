import { useQuery } from "@tanstack/react-query";
import { purchasingApi } from "../api/purchasingApi";

export function useSuppliers(params: { search?: string; status?: string; page?: number; size?: number }) {
  return useQuery({ queryKey: ["suppliers", params], queryFn: () => purchasingApi.listSuppliers(params) });
}

export function usePos(params: { search?: string; status?: string; page?: number; size?: number }) {
  return useQuery({ queryKey: ["pos", params], queryFn: () => purchasingApi.listPos(params) });
}

export function usePo(id?: number) {
  return useQuery({ queryKey: ["po", id], queryFn: () => purchasingApi.getPo(id!), enabled: !!id });
}

export function usePoSummary() {
  return useQuery({ queryKey: ["poSummary"], queryFn: purchasingApi.poSummary });
}

export function useReceipts(poId?: number) {
  return useQuery({ queryKey: ["receipts", poId], queryFn: () => purchasingApi.listReceipts(poId!), enabled: !!poId });
}