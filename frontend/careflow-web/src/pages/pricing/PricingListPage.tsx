import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import PricingSummaryCards from "../../components/pricing/PricingSummaryCards";
import PriceRuleTable from "../../components/pricing/PriceRuleTable";
import PriceBookDialog from "../../components/pricing/PriceBookDialog";
import ResolvePriceWidget from "../../components/pricing/ResolvePriceWidget";
import Loader from "../../components/common/Loader";
import { usePriceBooks, usePriceRules, usePricingSummary } from "../../hooks/usePricing";

type Tab = "rules" | "books";

export default function PricingListPage() {
  const [tab, setTab] = useState<Tab>("rules");
  const [search, setSearch] = useState("");
  const [bookId, setBookId] = useState("");
  const [activeOnly, setActiveOnly] = useState(true);
  const [page, setPage] = useState(0);
  const [bookDialog, setBookDialog] = useState(false);

  const { data: summary } = usePricingSummary();
  const { data: books = [] } = usePriceBooks(false);
  const { data: rulesData, isLoading } = usePriceRules({
    search: search || undefined,
    priceBookId: bookId ? Number(bookId) : undefined,
    activeOnly,
    page,
    size: 20,
  });

  const tabBtn = (k: Tab, label: string) => (
    <button onClick={() => setTab(k)}
      className={`px-4 py-2 text-sm border-b-2 ${tab === k ? "border-blue-600 text-blue-600 font-medium" : "border-transparent text-slate-600"}`}>
      {label}
    </button>
  );

  return (
    <div>
      <PageHeader
        title="Pricing Management"
        subtitle="Price books, price rules and price resolution"
        actions={
          <>
            <button onClick={() => setBookDialog(true)} className="px-3 py-2 text-sm border rounded">+ Price Book</button>
            <Link to="/pricing/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New Rule</Link>
          </>
        }
      />

      <PricingSummaryCards data={summary} />

      <ResolvePriceWidget />

      <div className="border-b my-4 flex gap-2">
        {tabBtn("rules", "Price Rules")}
        {tabBtn("books", `Price Books (${books.length})`)}
      </div>

      {tab === "rules" && (
        <>
          <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
            <div className="flex-1 min-w-[220px]">
              <label className="block text-xs text-slate-500 mb-1">Search</label>
              <input className="w-full border rounded px-3 py-1.5 text-sm"
                placeholder="Rule #, product code or name..."
                value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Price Book</label>
              <select className="border rounded px-3 py-1.5 text-sm" value={bookId}
                onChange={(e) => { setBookId(e.target.value); setPage(0); }}>
                <option value="">All</option>
                {books.map((b) => <option key={b.id} value={b.id}>{b.bookCode} â€” {b.bookName}</option>)}
              </select>
            </div>
            <label className="flex items-center gap-2 text-sm pb-2">
              <input type="checkbox" checked={activeOnly}
                onChange={(e) => { setActiveOnly(e.target.checked); setPage(0); }} />
              Active only
            </label>
            <button onClick={() => { setSearch(""); setBookId(""); setActiveOnly(true); setPage(0); }}
              className="text-sm text-slate-600 underline">Reset</button>
          </div>
          {isLoading ? <Loader /> : <PriceRuleTable rows={rulesData?.content ?? []} />}
          {rulesData && rulesData.totalPages > 1 && (
            <div className="flex justify-between items-center mt-4 text-sm">
              <div className="text-slate-500">Page {rulesData.page + 1} of {rulesData.totalPages}</div>
              <div className="flex gap-2">
                <button disabled={rulesData.first} onClick={() => setPage((p) => Math.max(0, p - 1))} className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
                <button disabled={rulesData.last} onClick={() => setPage((p) => p + 1)} className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
              </div>
            </div>
          )}
        </>
      )}

      {tab === "books" && (
        <div className="bg-white border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Code</th>
                <th className="text-left px-4 py-2">Name</th>
                <th className="text-left px-4 py-2">Description</th>
                <th className="text-left px-4 py-2">Default</th>
                <th className="text-left px-4 py-2">Active</th>
              </tr>
            </thead>
            <tbody>
              {books.map((b) => (
                <tr key={b.id} className="border-t">
                  <td className="px-4 py-2 font-mono">{b.bookCode}</td>
                  <td className="px-4 py-2">{b.bookName}</td>
                  <td className="px-4 py-2">{b.description ?? "â€”"}</td>
                  <td className="px-4 py-2">{b.isDefault ? "Yes" : "No"}</td>
                  <td className="px-4 py-2">{b.isActive ? "Yes" : "No"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <PriceBookDialog open={bookDialog} onClose={() => setBookDialog(false)} />
    </div>
  );
}