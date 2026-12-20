import type { Warehouse } from "../../types/inventory";

interface Props {
  search: string;
  warehouseId: string;
  lowStockOnly: boolean;
  warehouses: Warehouse[];
  onChange: (patch: { search?: string; warehouseId?: string; lowStockOnly?: boolean }) => void;
  onReset: () => void;
}

export default function StockFilters({ search, warehouseId, lowStockOnly, warehouses, onChange, onReset }: Props) {
  return (
    <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
      <div className="flex-1 min-w-[220px]">
        <label className="block text-xs text-slate-500 mb-1">Search</label>
        <input className="w-full border rounded px-3 py-1.5 text-sm"
          placeholder="Product name or code..."
          value={search} onChange={(e) => onChange({ search: e.target.value })} />
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">Warehouse</label>
        <select className="border rounded px-3 py-1.5 text-sm"
          value={warehouseId} onChange={(e) => onChange({ warehouseId: e.target.value })}>
          <option value="">All</option>
          {warehouses.map((w) => (
            <option key={w.id} value={w.id}>{w.warehouseCode} â€” {w.warehouseName}</option>
          ))}
        </select>
      </div>
      <label className="flex items-center gap-2 text-sm pb-2">
        <input type="checkbox" checked={lowStockOnly}
          onChange={(e) => onChange({ lowStockOnly: e.target.checked })} />
        Low stock only
      </label>
      <button onClick={onReset} className="text-sm text-slate-600 underline">Reset</button>
    </div>
  );
}