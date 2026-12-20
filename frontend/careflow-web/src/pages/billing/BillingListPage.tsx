import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import BillingSummaryCards, { BillingAmountCards } from "../../components/billing/BillingSummaryCards";
import InvoiceTable from "../../components/billing/InvoiceTable";
import Loader from "../../components/common/Loader";
import { useInvoices, useBillingSummary } from "../../hooks/useBilling";

export default function BillingListPage() {
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);

  const { data: summary } = useBillingSummary();
  const { data, isLoading } = useInvoices({
    search: search || undefined, status: status || undefined, page, size: 20,
  });

  return (
    <div>
      <PageHeader
        title="Billing Management"
        subtitle="Invoices, payments and outstanding balances"
        actions={
          <>
            <Link to="/billing/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New Invoice</Link>
          </>
        }
      />

      <BillingSummaryCards data={summary} />
      <BillingAmountCards data={summary} />

      <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
        <div className="flex-1 min-w-[220px]">
          <label className="block text-xs text-slate-500 mb-1">Search</label>
          <input className="w-full border rounded px-3 py-1.5 text-sm"
            placeholder="Invoice #, customer, order #..."
            value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Status</label>
          <select className="border rounded px-3 py-1.5 text-sm" value={status}
            onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
            <option value="">All</option>
            <option value="DRAFT">Draft</option>
            <option value="ISSUED">Issued</option>
            <option value="PARTIALLY_PAID">Partially Paid</option>
            <option value="PAID">Paid</option>
            <option value="CANCELLED">Cancelled</option>
          </select>
        </div>
        <button onClick={() => { setSearch(""); setStatus(""); setPage(0); }} className="text-sm text-slate-600 underline">Reset</button>
      </div>

      {isLoading ? <Loader /> : <InvoiceTable rows={data?.content ?? []} />}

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