import { axiosClient } from "./axiosClient";
import type { ApiResponse, CustomerType, Currency, SystemSettings } from "../types/customer";

export const lookupsApi = {
  customerTypes: async () => {
    const { data } = await axiosClient.get<ApiResponse<CustomerType[]>>("/api/v1/lookups/customer-types");
    return data.data;
  },
  currencies: async () => {
    const { data } = await axiosClient.get<ApiResponse<Currency[]>>("/api/v1/lookups/currencies");
    return data.data;
  },
  systemSettings: async () => {
    const { data } = await axiosClient.get<ApiResponse<SystemSettings>>("/api/v1/lookups/system-settings");
    return data.data;
  },
};