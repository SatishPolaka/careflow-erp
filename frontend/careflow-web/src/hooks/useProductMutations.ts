import { useMutation, useQueryClient } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";
import type { CreateProductRequest } from "../types/product";

export function useCreateProduct() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateProductRequest) => productsApi.create(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["products"] }),
  });
}

export function useUpdateProduct(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateProductRequest) => productsApi.update(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["products"] });
      qc.invalidateQueries({ queryKey: ["product", id] });
    },
  });
}

export function useChangeProductStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (productStatus: string) => productsApi.changeStatus(id, productStatus),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["products"] });
      qc.invalidateQueries({ queryKey: ["product", id] });
    },
  });
}