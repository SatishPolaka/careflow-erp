import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ContractSummaryCards from "../../components/contract/ContractSummaryCards";
import ContractTable from "../../components/contract/ContractTable";
import Loader from "../../components/common/Loader";
import { useContracts, useContractSummary } from "../../hooks/useContracts";

export default function ContractListPage() {
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);

  const { data: summary } = useContractSummary();
  const { data, isLoading } = useContracts({
    search: search || undefined, status: status || undefined, page, size: 20,
  });

  return (
    <div>
      <PageHeader
        title="Contract Management"
        subtitle="Customer contracts, pricing agreements and lifecycles"
        actions={<Link to="/contracts/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New Contract</Link>}
      />
      <ContractSummaryCards data={summary} />

      <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
        <div className="flex-1 min-w-[220px]">
          <label className="block text-xs text-slate-500 mb-1">Search</label>
          <input className="w-full border rounded px-3 py-1.5 text-sm"
            placeholder="Contract #, name, customer..."
            value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Status</label>
          <select className="border rounded px-3 py-1.5 text-sm" value={status}
            onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
            <option value="">All</option>
            <option value="DRAFT">Draft</option>
            <option value="ACTIVE">Active</option>
            <option value="EXPIRED">Expired</option>
            <option value="TERMINATED">Terminated</option>
          </select>
        </div>
        <button onClick={() => { setSearch(""); setStatus(""); setPage(0); }} className="text-sm text-slate-600 underline">Reset</button>
      </div>

      {isLoading ? <Loader /> : <ContractTable rows={data?.content ?? []} />}

      {data && data.totalPages > 1 && (
        <div className="flex justify-between items-center mt-4 text-sm">
          <div className="text-slate-500">Page {data.page + 1} of {data.totalPages}</div>
          <div className="flex gap-2">
            <button disabled={data.first} onClick={() => setPage((p) => Math.max(0, p - 1))} className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
            <button disabled={data.last} onClick={() => setPage((p) => p + 1)} className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
          </div>
        </div>
      )}
    </div>
  );
}