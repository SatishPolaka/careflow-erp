import { useQuery } from "@tanstack/react-query";
import { customersApi } from "../api/customersApi";
import type { CustomerListParams } from "../types/customer";

export function useCustomers(params: CustomerListParams) {
  return useQuery({ queryKey: ["customers", params], queryFn: () => customersApi.list(params) });
}