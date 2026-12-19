import { productAxiosClient } from "./productAxiosClient";
import type {
  ApiResponse, PageResponse, ProductDetail, ProductListParams,
  ProductSummary, CreateProductRequest, ProductCategory, UnitOfMeasure, Currency,
} from "../types/product";

export const productsApi = {
  list: async (params: ProductListParams) => {
    const { data } = await productAxiosClient.get<ApiResponse<PageResponse<ProductSummary>>>(
      "/api/v1/products", { params }
    );
    return data.data;
  },
  getById: async (id: number) => {
    const { data } = await productAxiosClient.get<ApiResponse<ProductDetail>>(`/api/v1/products/${id}`);
    return data.data;
  },
  create: async (payload: CreateProductRequest) => {
    const { data } = await productAxiosClient.post<ApiResponse<ProductDetail>>("/api/v1/products", payload);
    return data.data;
  },
  update: async (id: number, payload: CreateProductRequest) => {
    const { data } = await productAxiosClient.put<ApiResponse<ProductDetail>>(`/api/v1/products/${id}`, payload);
    return data.data;
  },
  changeStatus: async (id: number, productStatus: string) => {
    const { data } = await productAxiosClient.patch<ApiResponse<ProductDetail>>(
      `/api/v1/products/${id}/status`, { productStatus }
    );
    return data.data;
  },
  categories: async () => {
    const { data } = await productAxiosClient.get<ApiResponse<ProductCategory[]>>("/api/v1/lookups/product-categories");
    return data.data;
  },
  uoms: async () => {
    const { data } = await productAxiosClient.get<ApiResponse<UnitOfMeasure[]>>("/api/v1/lookups/units-of-measure");
    return data.data;
  },
  currencies: async () => {
    const { data } = await productAxiosClient.get<ApiResponse<Currency[]>>("/api/v1/lookups/currencies");
    return data.data;
  },
};