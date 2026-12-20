import type { StockBalance } from "../../types/inventory";

interface Props {
  rows: StockBalance[];
  onAdjust: (row: StockBalance) => void;
}

export default function StockTable({ rows, onAdjust }: Props) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Product</th>
            <th className="text-left px-4 py-2">Code</th>
            <th className="text-left px-4 py-2">Warehouse</th>
            <th className="text-left px-4 py-2">Qty On Hand</th>
            <th className="text-left px-4 py-2">Reorder Level</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((s) => (
            <tr key={s.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2">{s.productName}</td>
              <td className="px-4 py-2 font-mono">{s.productCode}</td>
              <td className="px-4 py-2">{s.warehouse.warehouseCode}</td>
              <td className="px-4 py-2 font-medium">{s.quantityOnHand}</td>
              <td className="px-4 py-2">{s.reorderLevel}</td>
              <td className="px-4 py-2">
                {s.lowStock
                  ? <span className="px-2 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">LOW</span>
                  : <span className="px-2 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800">OK</span>}
              </td>
              <td className="px-4 py-2 text-right">
                <button onClick={() => onAdjust(s)}
                  className="text-blue-600 hover:underline">Adjust</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}