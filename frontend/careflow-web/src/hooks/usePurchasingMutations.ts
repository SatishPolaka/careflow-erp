import { useMutation, useQueryClient } from "@tanstack/react-query";
import { purchasingApi } from "../api/purchasingApi";
import type { SupplierRequest, CreatePoRequest, CreateReceiptRequest } from "../types/purchasing";

export function useCreateSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: SupplierRequest) => purchasingApi.createSupplier(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["suppliers"] }),
  });
}

export function useChangeSupplierStatus() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) => purchasingApi.changeSupplierStatus(id, status),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["suppliers"] }),
  });
}

export function useCreatePo() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreatePoRequest) => purchasingApi.createPo(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["pos"] });
      qc.invalidateQueries({ queryKey: ["poSummary"] });
    },
  });
}

export function useChangePoStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ status, remarks, changedBy }: { status: string; remarks?: string; changedBy?: number }) =>
      purchasingApi.changePoStatus(id, status, remarks, changedBy),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["pos"] });
      qc.invalidateQueries({ queryKey: ["po", id] });
      qc.invalidateQueries({ queryKey: ["poSummary"] });
    },
  });
}

export function useRecordReceipt(poId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateReceiptRequest) => purchasingApi.recordReceipt(poId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["po", poId] });
      qc.invalidateQueries({ queryKey: ["receipts", poId] });
      qc.invalidateQueries({ queryKey: ["pos"] });
      qc.invalidateQueries({ queryKey: ["poSummary"] });
    },
  });
}