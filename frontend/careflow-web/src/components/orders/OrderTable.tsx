import { Link } from "react-router-dom";
import type { OrderSummary } from "../../types/order";
import StatusBadge from "../common/StatusBadge";

export default function OrderTable({ rows }: { rows: OrderSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Order #</th>
            <th className="text-left px-4 py-2">Customer</th>
            <th className="text-left px-4 py-2">Date</th>
            <th className="text-left px-4 py-2">Items</th>
            <th className="text-left px-4 py-2">Grand Total</th>
            <th className="text-left px-4 py-2">Currency</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((o) => (
            <tr key={o.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">
                <Link to={`/orders/${o.id}`} className="text-blue-600 hover:underline">{o.orderNumber}</Link>
              </td>
              <td className="px-4 py-2">{o.customerName}</td>
              <td className="px-4 py-2">{o.orderDate}</td>
              <td className="px-4 py-2">{o.itemCount}</td>
              <td className="px-4 py-2">{o.grandTotal.toLocaleString()}</td>
              <td className="px-4 py-2">{o.currencyCode}</td>
              <td className="px-4 py-2"><StatusBadge status={o.status} /></td>
              <td className="px-4 py-2 text-right space-x-3">
                <Link to={`/orders/${o.id}`} className="text-blue-600 hover:underline">View</Link>
                {o.status === "DRAFT" && (
                  <Link to={`/orders/${o.id}/edit`} className="text-slate-600 hover:underline">Edit</Link>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}