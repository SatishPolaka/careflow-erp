import { useMutation, useQueryClient } from "@tanstack/react-query";
import { contractApi } from "../api/contractApi";
import type { CreateContractRequest } from "../types/contract";

export function useCreateContract() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateContractRequest) => contractApi.create(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["contracts"] });
      qc.invalidateQueries({ queryKey: ["contractSummary"] });
    },
  });
}

export function useUpdateContract(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateContractRequest) => contractApi.update(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["contracts"] });
      qc.invalidateQueries({ queryKey: ["contract", id] });
    },
  });
}

export function useChangeContractStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ status, remarks, changedBy }: { status: string; remarks?: string; changedBy?: number }) =>
      contractApi.changeStatus(id, status, remarks, changedBy),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["contracts"] });
      qc.invalidateQueries({ queryKey: ["contract", id] });
      qc.invalidateQueries({ queryKey: ["contractSummary"] });
    },
  });
}