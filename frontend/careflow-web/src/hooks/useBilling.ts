import { useQuery } from "@tanstack/react-query";
import { billingApi } from "../api/billingApi";

export function useInvoices(params: { search?: string; status?: string; customerId?: number; page?: number; size?: number }) {
  return useQuery({ queryKey: ["invoices", params], queryFn: () => billingApi.list(params) });
}

export function useInvoice(id?: number) {
  return useQuery({ queryKey: ["invoice", id], queryFn: () => billingApi.getById(id!), enabled: !!id });
}

export function useBillingSummary() {
  return useQuery({ queryKey: ["billingSummary"], queryFn: billingApi.summary });
}