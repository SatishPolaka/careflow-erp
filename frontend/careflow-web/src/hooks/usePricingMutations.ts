import { useMutation, useQueryClient } from "@tanstack/react-query";
import { pricingApi } from "../api/pricingApi";
import type { PriceRuleRequest } from "../types/pricing";

export function useCreatePriceBook() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: { bookName: string; description?: string; isDefault?: boolean }) => pricingApi.createBook(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["priceBooks"] }),
  });
}

export function useCreatePriceRule() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: PriceRuleRequest) => pricingApi.createRule(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["priceRules"] });
      qc.invalidateQueries({ queryKey: ["pricingSummary"] });
    },
  });
}

export function useUpdatePriceRule(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: PriceRuleRequest) => pricingApi.updateRule(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["priceRules"] });
      qc.invalidateQueries({ queryKey: ["priceRule", id] });
      qc.invalidateQueries({ queryKey: ["priceHistory", id] });
    },
  });
}

export function useChangePriceRuleStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (isActive: boolean) => pricingApi.changeRuleStatus(id, isActive),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["priceRules"] });
      qc.invalidateQueries({ queryKey: ["priceRule", id] });
    },
  });
}