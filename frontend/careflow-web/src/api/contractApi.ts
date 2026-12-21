import { contractAxiosClient } from "./contractAxiosClient";
import type {
  ApiResponse, PageResponse, ContractSummary, ContractDetail,
  ContractSummaryCounts, CreateContractRequest,
} from "../types/contract";

export const contractApi = {
  list: async (params: { search?: string; status?: string; customerId?: number; activeOn?: string; page?: number; size?: number; sort?: string }) => {
    const { data } = await contractAxiosClient.get<ApiResponse<PageResponse<ContractSummary>>>(
      "/api/v1/contracts", { params }
    );
    return data.data;
  },
  getById: async (id: number) => {
    const { data } = await contractAxiosClient.get<ApiResponse<ContractDetail>>(`/api/v1/contracts/${id}`);
    return data.data;
  },
  create: async (payload: CreateContractRequest) => {
    const { data } = await contractAxiosClient.post<ApiResponse<ContractDetail>>("/api/v1/contracts", payload);
    return data.data;
  },
  update: async (id: number, payload: CreateContractRequest) => {
    const { data } = await contractAxiosClient.put<ApiResponse<ContractDetail>>(`/api/v1/contracts/${id}`, payload);
    return data.data;
  },
  changeStatus: async (id: number, status: string, remarks?: string, changedBy?: number) => {
    const { data } = await contractAxiosClient.patch<ApiResponse<ContractDetail>>(
      `/api/v1/contracts/${id}/status`, { status, remarks, changedBy }
    );
    return data.data;
  },
  summary: async () => {
    const { data } = await contractAxiosClient.get<ApiResponse<ContractSummaryCounts>>("/api/v1/contracts/summary");
    return data.data;
  },
};