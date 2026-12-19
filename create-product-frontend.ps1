$web = "E:\project\careflow-erp\frontend\careflow-web\src"

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

function W($path, $content) {
  $dir = Split-Path $path -Parent
  if (!(Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  [System.IO.File]::WriteAllText($path, $content, $utf8NoBom)
}

# ---------- api/productAxiosClient.ts ----------
W "$web\api\productAxiosClient.ts" @'
import axios from "axios";

const baseURL = import.meta.env.VITE_PRODUCT_API_BASE_URL || "http://localhost:8082";

export const productAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});
'@

# ---------- api/productsApi.ts ----------
W "$web\api\productsApi.ts" @'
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
'@

# ---------- types/product.ts ----------
W "$web\types\product.ts" @'
export interface ProductCategory { id: number; categoryCode: string; categoryName: string; }
export interface UnitOfMeasure { id: number; uomCode: string; uomName: string; }
export interface Currency { id: number; currencyCode: string; currencyName: string; currencySymbol: string; decimalPlaces: number; }

export interface ProductSummary {
  id: number;
  productCode: string;
  productName: string;
  category: ProductCategory;
  uom: UnitOfMeasure;
  currency: Currency;
  sku: string | null;
  listPrice: number;
  productStatus: string;
}

export interface ProductDetail extends ProductSummary {
  manufacturer: string | null;
  brand: string | null;
  hsnCode: string | null;
  description: string | null;
  costPrice: number;
  taxPercentage: number;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string; }
export interface PageResponse<T> {
  content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean;
}

export interface CreateProductRequest {
  productName: string;
  categoryId: number;
  uomId: number;
  currencyId: number;
  sku?: string;
  manufacturer?: string;
  brand?: string;
  hsnCode?: string;
  description?: string;
  listPrice?: number;
  costPrice?: number;
  taxPercentage?: number;
}

export interface ProductListParams {
  page?: number; size?: number; sort?: string; search?: string;
  status?: string; categoryId?: number; uomId?: number;
}
'@

# ---------- hooks/useProducts.ts ----------
W "$web\hooks\useProducts.ts" @'
import { useQuery } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";
import type { ProductListParams } from "../types/product";

export function useProducts(params: ProductListParams) {
  return useQuery({ queryKey: ["products", params], queryFn: () => productsApi.list(params) });
}
'@

# ---------- hooks/useProduct.ts ----------
W "$web\hooks\useProduct.ts" @'
import { useQuery } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";

export function useProduct(id?: number) {
  return useQuery({ queryKey: ["product", id], queryFn: () => productsApi.getById(id!), enabled: !!id });
}
'@

# ---------- hooks/useProductMutations.ts ----------
W "$web\hooks\useProductMutations.ts" @'
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";
import type { CreateProductRequest } from "../types/product";

export function useCreateProduct() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateProductRequest) => productsApi.create(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["products"] }),
  });
}

export function useUpdateProduct(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateProductRequest) => productsApi.update(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["products"] });
      qc.invalidateQueries({ queryKey: ["product", id] });
    },
  });
}

export function useChangeProductStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (productStatus: string) => productsApi.changeStatus(id, productStatus),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["products"] });
      qc.invalidateQueries({ queryKey: ["product", id] });
    },
  });
}
'@

# ---------- hooks/useProductLookups.ts ----------
W "$web\hooks\useProductLookups.ts" @'
import { useQuery } from "@tanstack/react-query";
import { productsApi } from "../api/productsApi";

export function useProductCategories() {
  return useQuery({ queryKey: ["plookup", "categories"], queryFn: productsApi.categories, staleTime: 600_000 });
}
export function useUnitsOfMeasure() {
  return useQuery({ queryKey: ["plookup", "uoms"], queryFn: productsApi.uoms, staleTime: 600_000 });
}
export function useProductCurrencies() {
  return useQuery({ queryKey: ["plookup", "currencies"], queryFn: productsApi.currencies, staleTime: 600_000 });
}
'@

# ---------- validators/productSchemas.ts ----------
W "$web\lib\validators\productSchemas.ts" @'
import { z } from "zod";

export const productFormSchema = z.object({
  productName: z.string().min(2, "Name must be at least 2 characters").max(200),
  categoryId: z.coerce.number().int().positive("Select a category"),
  uomId: z.coerce.number().int().positive("Select a UoM"),
  currencyId: z.coerce.number().int().positive("Select a currency"),
  sku: z.string().max(50).optional().or(z.literal("")),
  manufacturer: z.string().max(150).optional().or(z.literal("")),
  brand: z.string().max(100).optional().or(z.literal("")),
  hsnCode: z.string().max(20).optional().or(z.literal("")),
  description: z.string().max(500).optional().or(z.literal("")),
  listPrice: z.coerce.number().min(0, "Must be >= 0").optional(),
  costPrice: z.coerce.number().min(0, "Must be >= 0").optional(),
  taxPercentage: z.coerce.number().min(0).max(100, "Max 100").optional(),
});

export type ProductFormValues = z.infer<typeof productFormSchema>;
'@

# ---------- components/products/ProductSummaryCards.tsx ----------
W "$web\components\products\ProductSummaryCards.tsx" @'
export default function ProductSummaryCards({ total, active, inactive, discontinued }: {
  total: number; active: number; inactive: number; discontinued: number;
}) {
  const card = (label: string, value: number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-4 gap-4 mb-6">
      {card("Total Products", total, "text-slate-900")}
      {card("Active", active, "text-emerald-600")}
      {card("Inactive", inactive, "text-slate-600")}
      {card("Discontinued", discontinued, "text-red-600")}
    </div>
  );
}
'@

# ---------- components/products/ProductFilters.tsx ----------
W "$web\components\products\ProductFilters.tsx" @'
interface Props {
  search: string; status: string;
  onChange: (patch: { search?: string; status?: string }) => void;
  onReset: () => void;
}

export default function ProductFilters({ search, status, onChange, onReset }: Props) {
  return (
    <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
      <div className="flex-1 min-w-[220px]">
        <label className="block text-xs text-slate-500 mb-1">Search</label>
        <input className="w-full border rounded px-3 py-1.5 text-sm"
          placeholder="Name, product code, SKU..."
          value={search} onChange={(e) => onChange({ search: e.target.value })} />
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">Status</label>
        <select className="border rounded px-3 py-1.5 text-sm"
          value={status} onChange={(e) => onChange({ status: e.target.value })}>
          <option value="">All</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
          <option value="DISCONTINUED">Discontinued</option>
        </select>
      </div>
      <button onClick={onReset} className="text-sm text-slate-600 underline">Reset</button>
    </div>
  );
}
'@

# ---------- components/products/ProductTable.tsx ----------
W "$web\components\products\ProductTable.tsx" @'
import { Link } from "react-router-dom";
import type { ProductSummary } from "../../types/product";
import StatusBadge from "../common/StatusBadge";

export default function ProductTable({ rows }: { rows: ProductSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Product #</th>
            <th className="text-left px-4 py-2">Name</th>
            <th className="text-left px-4 py-2">Category</th>
            <th className="text-left px-4 py-2">UoM</th>
            <th className="text-left px-4 py-2">List Price</th>
            <th className="text-left px-4 py-2">Currency</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((p) => (
            <tr key={p.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">{p.productCode}</td>
              <td className="px-4 py-2">
                <Link to={`/products/${p.id}`} className="text-blue-600 hover:underline">{p.productName}</Link>
              </td>
              <td className="px-4 py-2">{p.category.categoryName}</td>
              <td className="px-4 py-2">{p.uom.uomCode}</td>
              <td className="px-4 py-2">{p.listPrice.toLocaleString()}</td>
              <td className="px-4 py-2">{p.currency.currencyCode}</td>
              <td className="px-4 py-2"><StatusBadge status={p.productStatus} /></td>
              <td className="px-4 py-2 text-right space-x-3">
                <Link to={`/products/${p.id}`} className="text-blue-600 hover:underline">View</Link>
                <Link to={`/products/${p.id}/edit`} className="text-slate-600 hover:underline">Edit</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
'@

Write-Host "Part A written (api, types, hooks, validators, list components)."