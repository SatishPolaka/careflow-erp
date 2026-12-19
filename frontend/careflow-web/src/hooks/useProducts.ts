import { useQuery } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";
import type { ProductListParams } from "../types/product";

export function useProducts(params: ProductListParams) {
  return useQuery({ queryKey: ["products", params], queryFn: () => productsApi.list(params) });
}