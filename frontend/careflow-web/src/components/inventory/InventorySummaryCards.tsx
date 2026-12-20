import type { InventorySummary } from "../../types/inventory";

export default function InventorySummaryCards({ data }: { data?: InventorySummary }) {
  const card = (label: string, value: number | undefined, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value ?? 0}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-4 gap-4 mb-6">
      {card("Stock Rows", data?.totalStockRows, "text-slate-900")}
      {card("Total Quantity", data?.totalQuantity, "text-blue-600")}
      {card("Low Stock", data?.lowStockCount, "text-red-600")}
      {card("Warehouses", data?.warehouseCount, "text-emerald-600")}
    </div>
  );
}