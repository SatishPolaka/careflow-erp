import { Link } from "react-router-dom";
import type { InvoiceSummary } from "../../types/billing";
import StatusBadge from "../common/StatusBadge";

export default function InvoiceTable({ rows }: { rows: InvoiceSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Invoice #</th>
            <th className="text-left px-4 py-2">Customer</th>
            <th className="text-left px-4 py-2">Order</th>
            <th className="text-left px-4 py-2">Date</th>
            <th className="text-left px-4 py-2">Due</th>
            <th className="text-left px-4 py-2">Grand Total</th>
            <th className="text-left px-4 py-2">Paid</th>
            <th className="text-left px-4 py-2">Balance</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((i) => (
            <tr key={i.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">
                <Link to={`/billing/${i.id}`} className="text-blue-600 hover:underline">{i.invoiceNumber}</Link>
              </td>
              <td className="px-4 py-2">{i.customerName}</td>
              <td className="px-4 py-2 font-mono text-xs">{i.orderNumber ?? "â€”"}</td>
              <td className="px-4 py-2">{i.invoiceDate}</td>
              <td className="px-4 py-2">{i.dueDate ?? "â€”"}</td>
              <td className="px-4 py-2">{i.grandTotal.toLocaleString()}</td>
              <td className="px-4 py-2">{i.amountPaid.toLocaleString()}</td>
              <td className="px-4 py-2 font-medium">{i.balanceDue.toLocaleString()}</td>
              <td className="px-4 py-2"><StatusBadge status={i.status} /></td>
              <td className="px-4 py-2 text-right">
                <Link to={`/billing/${i.id}`} className="text-blue-600 hover:underline">View</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}