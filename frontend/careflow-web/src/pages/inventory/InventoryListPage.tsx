import { useState } from "react";
import PageHeader from "../../components/common/PageHeader";
import InventorySummaryCards from "../../components/inventory/InventorySummaryCards";
import StockFilters from "../../components/inventory/StockFilters";
import StockTable from "../../components/inventory/StockTable";
import TransactionTable from "../../components/inventory/TransactionTable";
import OpeningStockDialog from "../../components/inventory/OpeningStockDialog";
import AdjustStockDialog from "../../components/inventory/AdjustStockDialog";
import CreateWarehouseDialog from "../../components/inventory/CreateWarehouseDialog";
import Loader from "../../components/common/Loader";
import { useInventorySummary, useStock, useTransactions, useWarehouses } from "../../hooks/useInventory";
import type { StockBalance } from "../../types/inventory";

type Tab = "stock" | "transactions" | "warehouses";

export default function InventoryListPage() {
  const [tab, setTab] = useState<Tab>("stock");

  // Stock filters
  const [search, setSearch] = useState("");
  const [warehouseId, setWarehouseId] = useState("");
  const [lowStockOnly, setLowStockOnly] = useState(false);
  const [stockPage, setStockPage] = useState(0);

  // Dialog state
  const [openingOpen, setOpeningOpen] = useState(false);
  const [adjustRow, setAdjustRow] = useState<StockBalance | null>(null);
  const [warehouseOpen, setWarehouseOpen] = useState(false);

  const { data: summary } = useInventorySummary();
  const { data: warehouses = [] } = useWarehouses(true);

  const { data: stockData, isLoading: stockLoading } = useStock({
    search: search || undefined,
    warehouseId: warehouseId ? Number(warehouseId) : undefined,
    lowStockOnly,
    page: stockPage,
    size: 20,
    sort: "productName,asc",
  });

  const { data: txData, isLoading: txLoading } = useTransactions({ page: 0, size: 50, sort: "createdAt,desc" });

  const tabBtn = (k: Tab, label: string) => (
    <button onClick={() => setTab(k)}
      className={`px-4 py-2 text-sm border-b-2 ${tab === k ? "border-blue-600 text-blue-600 font-medium" : "border-transparent text-slate-600"}`}>
      {label}
    </button>
  );

  return (
    <div>
      <PageHeader
        title="Inventory Management"
        subtitle="Warehouses, stock balances and stock movements"
        actions={
          <>
            <button onClick={() => setWarehouseOpen(true)} className="px-3 py-2 text-sm border rounded">+ Warehouse</button>
            <button onClick={() => setOpeningOpen(true)} className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ Opening Stock</button>
          </>
        }
      />

      <InventorySummaryCards data={summary} />

      <div className="border-b mb-4 flex gap-2">
        {tabBtn("stock", "Stock Balances")}
        {tabBtn("transactions", "Transactions")}
        {tabBtn("warehouses", `Warehouses (${warehouses.length})`)}
      </div>

      {tab === "stock" && (
        <>
          <StockFilters
            search={search} warehouseId={warehouseId} lowStockOnly={lowStockOnly}
            warehouses={warehouses}
            onChange={(p) => {
              if (p.search !== undefined) { setSearch(p.search); setStockPage(0); }
              if (p.warehouseId !== undefined) { setWarehouseId(p.warehouseId); setStockPage(0); }
              if (p.lowStockOnly !== undefined) { setLowStockOnly(p.lowStockOnly); setStockPage(0); }
            }}
            onReset={() => { setSearch(""); setWarehouseId(""); setLowStockOnly(false); setStockPage(0); }}
          />
          {stockLoading ? <Loader /> : <StockTable rows={stockData?.content ?? []} onAdjust={(row) => setAdjustRow(row)} />}
          {stockData && stockData.totalPages > 1 && (
            <div className="flex justify-between items-center mt-4 text-sm">
              <div className="text-slate-500">Page {stockData.page + 1} of {stockData.totalPages}</div>
              <div className="flex gap-2">
                <button disabled={stockData.first} onClick={() => setStockPage((p) => Math.max(0, p - 1))}
                  className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
                <button disabled={stockData.last} onClick={() => setStockPage((p) => p + 1)}
                  className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
              </div>
            </div>
          )}
        </>
      )}

      {tab === "transactions" && (
        txLoading ? <Loader /> : <TransactionTable rows={txData?.content ?? []} />
      )}

      {tab === "warehouses" && (
        <div className="bg-white border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Code</th>
                <th className="text-left px-4 py-2">Name</th>
                <th className="text-left px-4 py-2">City</th>
                <th className="text-left px-4 py-2">State</th>
                <th className="text-left px-4 py-2">Country</th>
                <th className="text-left px-4 py-2">Active</th>
              </tr>
            </thead>
            <tbody>
              {warehouses.map((w) => (
                <tr key={w.id} className="border-t">
                  <td className="px-4 py-2 font-mono">{w.warehouseCode}</td>
                  <td className="px-4 py-2">{w.warehouseName}</td>
                  <td className="px-4 py-2">{w.city ?? "â€”"}</td>
                  <td className="px-4 py-2">{w.state ?? "â€”"}</td>
                  <td className="px-4 py-2">{w.country ?? "â€”"}</td>
                  <td className="px-4 py-2">{w.isActive ? "Yes" : "No"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <OpeningStockDialog open={openingOpen} onClose={() => setOpeningOpen(false)} warehouses={warehouses} />
      <AdjustStockDialog row={adjustRow} onClose={() => setAdjustRow(null)} />
      <CreateWarehouseDialog open={warehouseOpen} onClose={() => setWarehouseOpen(false)} />
    </div>
  );
}