import { useQuery } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";

export function useProductCategories() {
  return useQuery({ queryKey: ["plookup", "categories"], queryFn: productsApi.categories, staleTime: 600_000 });
}
export function useUnitsOfMeasure() {
  return useQuery({ queryKey: ["plookup", "uoms"], queryFn: productsApi.uoms, staleTime: 600_000 });
}
export function useProductCurrencies() {
  return useQuery({ queryKey: ["plookup", "currencies"], queryFn: productsApi.currencies, staleTime: 600_000 });
}