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
          <div className="text-slate-500">Page {data.page + 1} of {data.totalPages} â€” {data.totalElements} total</div>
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