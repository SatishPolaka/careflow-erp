$web = "E:\project\careflow-erp\frontend\careflow-web\src"
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

function W($path, $content) {
  $dir = Split-Path $path -Parent
  if (!(Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  [System.IO.File]::WriteAllText($path, $content, $utf8NoBom)
}

# ---------- components/products/ProductForm.tsx ----------
W "$web\components\products\ProductForm.tsx" @'
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { productFormSchema, type ProductFormValues } from "../../lib/validators/productSchemas";
import { useProductCategories, useUnitsOfMeasure, useProductCurrencies } from "../../hooks/useProductLookups";
import type { ProductDetail } from "../../types/product";

interface Props {
  initial?: ProductDetail;
  onSubmit: (values: ProductFormValues) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

export default function ProductForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const { data: categories = [] } = useProductCategories();
  const { data: uoms = [] } = useUnitsOfMeasure();
  const { data: currencies = [] } = useProductCurrencies();

  const { register, handleSubmit, formState: { errors } } = useForm<ProductFormValues>({
    resolver: zodResolver(productFormSchema),
    defaultValues: initial
      ? {
          productName: initial.productName,
          categoryId: initial.category.id,
          uomId: initial.uom.id,
          currencyId: initial.currency.id,
          sku: initial.sku ?? "",
          manufacturer: initial.manufacturer ?? "",
          brand: initial.brand ?? "",
          hsnCode: initial.hsnCode ?? "",
          description: initial.description ?? "",
          listPrice: initial.listPrice,
          costPrice: initial.costPrice,
          taxPercentage: initial.taxPercentage,
        }
      : {
          productName: "", categoryId: 0, uomId: 0, currencyId: 0,
          sku: "", manufacturer: "", brand: "", hsnCode: "", description: "",
          listPrice: 0, costPrice: 0, taxPercentage: 0,
        },
  });

  const field = (label: string, node: React.ReactNode, err?: string) => (
    <div>
      <label className="block text-xs text-slate-500 mb-1">{label}</label>
      {node}
      {err && <p className="text-xs text-red-600 mt-1">{err}</p>}
    </div>
  );

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="bg-white border rounded-lg p-6 space-y-6 max-w-3xl">
      <h2 className="text-lg font-semibold">Product Information</h2>
      <div className="grid grid-cols-2 gap-4">
        {field("Product Name *", <input {...register("productName")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.productName?.message)}
        {field("Category *",
          <select {...register("categoryId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.categoryName}</option>)}
          </select>, errors.categoryId?.message)}
        {field("Unit of Measure *",
          <select {...register("uomId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {uoms.map((u) => <option key={u.id} value={u.id}>{u.uomCode} - {u.uomName}</option>)}
          </select>, errors.uomId?.message)}
        {field("Currency *",
          <select {...register("currencyId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {currencies.map((c) => <option key={c.id} value={c.id}>{c.currencyCode} - {c.currencyName}</option>)}
          </select>, errors.currencyId?.message)}
        {field("SKU", <input {...register("sku")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Manufacturer", <input {...register("manufacturer")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Brand", <input {...register("brand")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("HSN Code", <input {...register("hsnCode")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("List Price", <input type="number" step="0.01" {...register("listPrice")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.listPrice?.message)}
        {field("Cost Price", <input type="number" step="0.01" {...register("costPrice")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.costPrice?.message)}
        {field("Tax %", <input type="number" step="0.01" {...register("taxPercentage")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.taxPercentage?.message)}
      </div>
      {field("Description", <textarea {...register("description")} rows={3} className="w-full border rounded px-3 py-1.5 text-sm" />)}
      <div className="flex justify-end gap-3 pt-2 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={submitting} className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Product"}
        </button>
      </div>
    </form>
  );
}
'@

# ---------- components/products/ProductStatusDialog.tsx ----------
W "$web\components\products\ProductStatusDialog.tsx" @'
import { useState } from "react";
import { useChangeProductStatus } from "../../hooks/useProductMutations";

export default function ProductStatusDialog({
  productId, currentStatus, open, onClose,
}: { productId: number; currentStatus: string; open: boolean; onClose: () => void; }) {
  const [status, setStatus] = useState(currentStatus);
  const mut = useChangeProductStatus(productId);
  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-sm space-y-4">
        <h3 className="font-semibold">Change Product Status</h3>
        <select className="w-full border rounded px-3 py-1.5 text-sm"
          value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="ACTIVE">ACTIVE</option>
          <option value="INACTIVE">INACTIVE</option>
          <option value="DISCONTINUED">DISCONTINUED</option>
        </select>
        <div className="flex justify-end gap-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button onClick={() => mut.mutate(status, { onSuccess: onClose })} disabled={mut.isPending}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Updating..." : "Update"}
          </button>
        </div>
      </div>
    </div>
  );
}
'@

# ---------- pages/products/ProductListPage.tsx ----------
W "$web\pages\products\ProductListPage.tsx" @'
import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ProductSummaryCards from "../../components/products/ProductSummaryCards";
import ProductFilters from "../../components/products/ProductFilters";
import ProductTable from "../../components/products/ProductTable";
import Loader from "../../components/common/Loader";
import { useProducts } from "../../hooks/useProducts";

export default function ProductListPage() {
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);

  const { data, isLoading } = useProducts({ search: search || undefined, status: status || undefined, page, size: 20 });
  const rows = data?.content ?? [];
  const total = data?.totalElements ?? 0;
  const active = rows.filter((r) => r.productStatus === "ACTIVE").length;
  const inactive = rows.filter((r) => r.productStatus === "INACTIVE").length;
  const discontinued = rows.filter((r) => r.productStatus === "DISCONTINUED").length;

  return (
    <div>
      <PageHeader
        title="Product Management"
        subtitle="Manage product catalogue, categories and units of measure"
        actions={<Link to="/products/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ Add Product</Link>}
      />
      <ProductSummaryCards total={total} active={active} inactive={inactive} discontinued={discontinued} />
      <ProductFilters
        search={search} status={status}
        onChange={(patch) => {
          if (patch.search !== undefined) { setSearch(patch.search); setPage(0); }
          if (patch.status !== undefined) { setStatus(patch.status); setPage(0); }
        }}
        onReset={() => { setSearch(""); setStatus(""); setPage(0); }}
      />
      {isLoading ? <Loader /> : <ProductTable rows={rows} />}
      {data && data.totalPages > 1 && (
        <div className="flex justify-between items-center mt-4 text-sm">
          <div className="text-slate-500">Page {data.page + 1} of {data.totalPages} — {data.totalElements} total</div>
          <div className="flex gap-2">
            <button disabled={data.first} onClick={() => setPage((p) => Math.max(0, p - 1))}
              className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
            <button disabled={data.last} onClick={() => setPage((p) => p + 1)}
              className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
          </div>
        </div>
      )}
    </div>
  );
}
'@

# ---------- pages/products/ProductCreatePage.tsx ----------
W "$web\pages\products\ProductCreatePage.tsx" @'
import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ProductForm from "../../components/products/ProductForm";
import { useCreateProduct } from "../../hooks/useProductMutations";
import type { ProductFormValues } from "../../lib/validators/productSchemas";

export default function ProductCreatePage() {
  const nav = useNavigate();
  const mut = useCreateProduct();

  const onSubmit = (values: ProductFormValues) => {
    mut.mutate(values, { onSuccess: (created) => nav(`/products/${created.id}`) });
  };

  return (
    <div>
      <PageHeader title="Create Product" subtitle="Register a new product in CareFlow ERP" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create product"}
        </div>
      )}
      <ProductForm onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav("/products")} />
    </div>
  );
}
'@

# ---------- pages/products/ProductEditPage.tsx ----------
W "$web\pages\products\ProductEditPage.tsx" @'
import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ProductForm from "../../components/products/ProductForm";
import Loader from "../../components/common/Loader";
import { useProduct } from "../../hooks/useProduct";
import { useUpdateProduct } from "../../hooks/useProductMutations";
import type { ProductFormValues } from "../../lib/validators/productSchemas";

export default function ProductEditPage() {
  const { id } = useParams();
  const productId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useProduct(productId);
  const mut = useUpdateProduct(productId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Product not found.</div>;

  const onSubmit = (values: ProductFormValues) => {
    mut.mutate(values, { onSuccess: () => nav(`/products/${productId}`) });
  };

  return (
    <div>
      <PageHeader title={`Edit ${data.productName}`} subtitle={data.productCode} />
      <ProductForm initial={data} onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav(`/products/${productId}`)} />
    </div>
  );
}
'@

# ---------- pages/products/ProductDetailPage.tsx ----------
W "$web\pages\products\ProductDetailPage.tsx" @'
import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import ProductStatusDialog from "../../components/products/ProductStatusDialog";
import { useProduct } from "../../hooks/useProduct";

export default function ProductDetailPage() {
  const { id } = useParams();
  const productId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useProduct(productId);
  const [statusOpen, setStatusOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Product not found.</div>;

  return (
    <div>
      <PageHeader
        title={data.productName}
        subtitle={`${data.productCode} · ${data.category.categoryName}`}
        actions={
          <>
            <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            <button onClick={() => nav(`/products/${productId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            <Link to="/products" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.productStatus} /></div>
        <div><span className="text-slate-500">SKU: </span>{data.sku ?? "—"}</div>
        <div><span className="text-slate-500">Category: </span>{data.category.categoryName}</div>
        <div><span className="text-slate-500">UoM: </span>{data.uom.uomCode} ({data.uom.uomName})</div>
        <div><span className="text-slate-500">Currency: </span>{data.currency.currencyCode} ({data.currency.currencySymbol})</div>
        <div><span className="text-slate-500">Manufacturer: </span>{data.manufacturer ?? "—"}</div>
        <div><span className="text-slate-500">Brand: </span>{data.brand ?? "—"}</div>
        <div><span className="text-slate-500">HSN: </span>{data.hsnCode ?? "—"}</div>
        <div><span className="text-slate-500">List Price: </span>{data.listPrice.toLocaleString()}</div>
        <div><span className="text-slate-500">Cost Price: </span>{data.costPrice.toLocaleString()}</div>
        <div><span className="text-slate-500">Tax: </span>{data.taxPercentage}%</div>
        <div><span className="text-slate-500">Created: </span>{new Date(data.createdAt).toLocaleString()}</div>
        <div className="col-span-2"><span className="text-slate-500">Description: </span>{data.description ?? "—"}</div>
      </div>

      <ProductStatusDialog
        productId={productId}
        currentStatus={data.productStatus}
        open={statusOpen}
        onClose={() => setStatusOpen(false)}
      />
    </div>
  );
}
'@

Write-Host "Part B written (form, dialog, pages)."