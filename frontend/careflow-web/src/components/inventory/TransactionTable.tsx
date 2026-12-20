import type { InventoryTransaction } from "../../types/inventory";

export default function TransactionTable({ rows }: { rows: InventoryTransaction[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Date</th>
            <th className="text-left px-4 py-2">Product</th>
            <th className="text-left px-4 py-2">Warehouse</th>
            <th className="text-left px-4 py-2">Type</th>
            <th className="text-left px-4 py-2">Delta</th>
            <th className="text-left px-4 py-2">Qty After</th>
            <th className="text-left px-4 py-2">Remarks</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((t) => (
            <tr key={t.id} className="border-t">
              <td className="px-4 py-2 text-xs">{new Date(t.createdAt).toLocaleString()}</td>
              <td className="px-4 py-2">{t.productName}</td>
              <td className="px-4 py-2">{t.warehouseCode}</td>
              <td className="px-4 py-2 text-xs">{t.transactionType}</td>
              <td className={`px-4 py-2 font-medium ${t.quantityDelta < 0 ? "text-red-600" : "text-emerald-600"}`}>
                {t.quantityDelta > 0 ? "+" : ""}{t.quantityDelta}
              </td>
              <td className="px-4 py-2">{t.quantityAfter}</td>
              <td className="px-4 py-2">{t.remarks ?? "â€”"}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}