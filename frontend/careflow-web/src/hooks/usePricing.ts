import { useQuery } from "@tanstack/react-query";
import { pricingApi } from "../api/pricingApi";

export function usePriceBooks(activeOnly = true) {
  return useQuery({ queryKey: ["priceBooks", activeOnly], queryFn: () => pricingApi.listBooks(activeOnly), staleTime: 300_000 });
}

export function usePriceRules(params: { search?: string; priceBookId?: number; activeOnly?: boolean; effectiveOn?: string; page?: number; size?: number }) {
  return useQuery({ queryKey: ["priceRules", params], queryFn: () => pricingApi.listRules(params) });
}

export function usePriceRule(id?: number) {
  return useQuery({ queryKey: ["priceRule", id], queryFn: () => pricingApi.getRule(id!), enabled: !!id });
}

export function usePriceHistory(id?: number) {
  return useQuery({ queryKey: ["priceHistory", id], queryFn: () => pricingApi.ruleHistory(id!), enabled: !!id });
}

export function usePricingSummary() {
  return useQuery({ queryKey: ["pricingSummary"], queryFn: pricingApi.summary });
}