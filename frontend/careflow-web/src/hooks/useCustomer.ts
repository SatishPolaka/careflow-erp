import { useQuery } from "@tanstack/react-query";
import { customersApi } from "../api/customersApi";

export function useCustomer(id?: number) {
  return useQuery({ queryKey: ["customer", id], queryFn: () => customersApi.getById(id!), enabled: !!id });
}