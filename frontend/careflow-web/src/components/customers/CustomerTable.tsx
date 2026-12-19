import { Link } from "react-router-dom";
import type { CustomerSummary } from "../../types/customer";
import StatusBadge from "../common/StatusBadge";

export default function CustomerTable({ rows }: { rows: CustomerSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Customer #</th>
            <th className="text-left px-4 py-2">Name</th>
            <th className="text-left px-4 py-2">Type</th>
            <th className="text-left px-4 py-2">Currency</th>
            <th className="text-left px-4 py-2">Email</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((c) => (
            <tr key={c.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">{c.customerNumber}</td>
              <td className="px-4 py-2">
                <Link to={`/customers/${c.id}`} className="text-blue-600 hover:underline">{c.customerName}</Link>
              </td>
              <td className="px-4 py-2">{c.customerType.typeName}</td>
              <td className="px-4 py-2">{c.currency.currencyCode}</td>
              <td className="px-4 py-2">{c.primaryEmail ?? "—"}</td>
              <td className="px-4 py-2"><StatusBadge status={c.accountStatus} /></td>
              <td className="px-4 py-2 text-right space-x-3">
                <Link to={`/customers/${c.id}`} className="text-blue-600 hover:underline">View</Link>
                <Link to={`/customers/${c.id}/edit`} className="text-slate-600 hover:underline">Edit</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}