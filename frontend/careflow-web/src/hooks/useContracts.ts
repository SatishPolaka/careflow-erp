import { useQuery } from "@tanstack/react-query";
import { contractApi } from "../api/contractApi";

export function useContracts(params: { search?: string; status?: string; customerId?: number; activeOn?: string; page?: number; size?: number }) {
  return useQuery({ queryKey: ["contracts", params], queryFn: () => contractApi.list(params) });
}

export function useContract(id?: number) {
  return useQuery({ queryKey: ["contract", id], queryFn: () => contractApi.getById(id!), enabled: !!id });
}

export function useContractSummary() {
  return useQuery({ queryKey: ["contractSummary"], queryFn: contractApi.summary });
}