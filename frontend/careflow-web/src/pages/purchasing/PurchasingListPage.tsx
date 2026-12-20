import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import PoSummaryCards from "../../components/purchasing/PoSummaryCards";
import PoTable from "../../components/purchasing/PoTable";
import SupplierTable from "../../components/purchasing/SupplierTable";
import SupplierDialog from "../../components/purchasing/SupplierDialog";
import Loader from "../../components/common/Loader";
import { usePos, usePoSummary, useSuppliers } from "../../hooks/usePurchasing";

type Tab = "pos" | "suppliers";

export default function PurchasingListPage() {
  const [tab, setTab] = useState<Tab>("pos");
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [supplierOpen, setSupplierOpen] = useState(false);

  const { data: summary } = usePoSummary();
  const { data: poData, isLoading: poLoading } = usePos({
    search: search || undefined, status: status || undefined, page, size: 20,
  });
  const { data: supData, isLoading: supLoading } = useSuppliers({ page: 0, size: 50 });

  const tabBtn = (k: Tab, label: string) => (
    <button onClick={() => setTab(k)}
      className={`px-4 py-2 text-sm border-b-2 ${tab === k ? "border-blue-600 text-blue-600 font-medium" : "border-transparent text-slate-600"}`}>
      {label}
    </button>
  );

  return (
    <div>
      <PageHeader
        title="Purchasing Management"
        subtitle="Suppliers, Purchase Orders and Goods Receipts"
        actions={
          <>
            <button onClick={() => setSupplierOpen(true)} className="px-3 py-2 text-sm border rounded">+ Supplier</button>
            <Link to="/purchasing/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New PO</Link>
          </>
        }
      />

      <PoSummaryCards data={summary} />

      <div className="border-b mb-4 flex gap-2">
        {tabBtn("pos", "Purchase Orders")}
        {tabBtn("suppliers", `Suppliers (${supData?.totalElements ?? 0})`)}
      </div>

      {tab === "pos" && (
        <>
          <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
            <div className="flex-1 min-w-[220px]">
              <label className="block text-xs text-slate-500 mb-1">Search</label>
              <input className="w-full border rounded px-3 py-1.5 text-sm"
                placeholder="PO # or supplier name..."
                value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Status</label>
              <select className="border rounded px-3 py-1.5 text-sm" value={status}
                onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
                <option value="">All</option>
                <option value="DRAFT">Draft</option>
                <option value="APPROVED">Approved</option>
                <option value="ORDERED">Ordered</option>
                <option value="PARTIALLY_RECEIVED">Partially Received</option>
                <option value="RECEIVED">Received</option>
                <option value="CANCELLED">Cancelled</option>
              </select>
            </div>
            <button onClick={() => { setSearch(""); setStatus(""); setPage(0); }} className="text-sm text-slate-600 underline">Reset</button>
          </div>
          {poLoading ? <Loader /> : <PoTable rows={poData?.content ?? []} />}
          {poData && poData.totalPages > 1 && (
            <div className="flex justify-between items-center mt-4 text-sm">
              <div className="text-slate-500">Page {poData.page + 1} of {poData.totalPages}</div>
              <div className="flex gap-2">
                <button disabled={poData.first} onClick={() => setPage((p) => Math.max(0, p - 1))} className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
                <button disabled={poData.last} onClick={() => setPage((p) => p + 1)} className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
              </div>
            </div>
          )}
        </>
      )}

      {tab === "suppliers" && (
        supLoading ? <Loader /> : <SupplierTable rows={supData?.content ?? []} />
      )}

      <SupplierDialog open={supplierOpen} onClose={() => setSupplierOpen(false)} />
    </div>
  );
}