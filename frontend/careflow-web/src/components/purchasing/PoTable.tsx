import { Link } from "react-router-dom";
import type { PoSummary } from "../../types/purchasing";
import StatusBadge from "../common/StatusBadge";

export default function PoTable({ rows }: { rows: PoSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">PO #</th>
            <th className="text-left px-4 py-2">Supplier</th>
            <th className="text-left px-4 py-2">Date</th>
            <th className="text-left px-4 py-2">Items</th>
            <th className="text-left px-4 py-2">Grand Total</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((p) => (
            <tr key={p.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">
                <Link to={`/purchasing/${p.id}`} className="text-blue-600 hover:underline">{p.poNumber}</Link>
              </td>
              <td className="px-4 py-2">{p.supplierName}</td>
              <td className="px-4 py-2">{p.orderDate}</td>
              <td className="px-4 py-2">{p.itemCount}</td>
              <td className="px-4 py-2">{p.grandTotal.toLocaleString()}</td>
              <td className="px-4 py-2"><StatusBadge status={p.status} /></td>
              <td className="px-4 py-2 text-right">
                <Link to={`/purchasing/${p.id}`} className="text-blue-600 hover:underline">View</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}