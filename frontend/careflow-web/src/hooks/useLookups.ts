import { useQuery } from "@tanstack/react-query";
import { lookupsApi } from "../api/lookupsApi";

export function useCustomerTypes() {
  return useQuery({ queryKey: ["lookup", "customerTypes"], queryFn: lookupsApi.customerTypes, staleTime: 600_000 });
}
export function useCurrencies() {
  return useQuery({ queryKey: ["lookup", "currencies"], queryFn: lookupsApi.currencies, staleTime: 600_000 });
}
export function useSystemSettings() {
  return useQuery({ queryKey: ["lookup", "systemSettings"], queryFn: lookupsApi.systemSettings, staleTime: 600_000 });
}