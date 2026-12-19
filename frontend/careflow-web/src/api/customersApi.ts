import { axiosClient } from "./axiosClient";
import type {
  ApiResponse, CustomerDetail, CustomerListParams, CustomerSummary,
  CreateCustomerRequest, PageResponse, Contact, Address, Branch,
} from "../types/customer";

export const customersApi = {
  list: async (params: CustomerListParams) => {
    const { data } = await axiosClient.get<ApiResponse<PageResponse<CustomerSummary>>>(
      "/api/v1/customers", { params }
    );
    return data.data;
  },
  getById: async (id: number) => {
    const { data } = await axiosClient.get<ApiResponse<CustomerDetail>>(`/api/v1/customers/${id}`);
    return data.data;
  },
  create: async (payload: CreateCustomerRequest) => {
    const { data } = await axiosClient.post<ApiResponse<CustomerDetail>>("/api/v1/customers", payload);
    return data.data;
  },
  update: async (id: number, payload: CreateCustomerRequest) => {
    const { data } = await axiosClient.put<ApiResponse<CustomerDetail>>(`/api/v1/customers/${id}`, payload);
    return data.data;
  },
  changeStatus: async (id: number, accountStatus: string) => {
    const { data } = await axiosClient.patch<ApiResponse<CustomerDetail>>(`/api/v1/customers/${id}/status`, { accountStatus });
    return data.data;
  },
  listContacts: async (customerId: number) => {
    const { data } = await axiosClient.get<ApiResponse<Contact[]>>(`/api/v1/customers/${customerId}/contacts`);
    return data.data;
  },
  addContact: async (customerId: number, payload: Partial<Contact>) => {
    const { data } = await axiosClient.post<ApiResponse<Contact>>(`/api/v1/customers/${customerId}/contacts`, payload);
    return data.data;
  },
  listAddresses: async (customerId: number) => {
    const { data } = await axiosClient.get<ApiResponse<Address[]>>(`/api/v1/customers/${customerId}/addresses`);
    return data.data;
  },
  addAddress: async (customerId: number, payload: Partial<Address>) => {
    const { data } = await axiosClient.post<ApiResponse<Address>>(`/api/v1/customers/${customerId}/addresses`, payload);
    return data.data;
  },
  listBranches: async (customerId: number) => {
    const { data } = await axiosClient.get<ApiResponse<Branch[]>>(`/api/v1/customers/${customerId}/branches`);
    return data.data;
  },
  addBranch: async (customerId: number, payload: Partial<Branch>) => {
    const { data } = await axiosClient.post<ApiResponse<Branch>>(`/api/v1/customers/${customerId}/branches`, payload);
    return data.data;
  },
};