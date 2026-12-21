import { Link } from "react-router-dom";
import type { ContractSummary } from "../../types/contract";
import StatusBadge from "../common/StatusBadge";

export default function ContractTable({ rows }: { rows: ContractSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Contract #</th>
            <th className="text-left px-4 py-2">Name</th>
            <th className="text-left px-4 py-2">Customer</th>
            <th className="text-left px-4 py-2">Period</th>
            <th className="text-left px-4 py-2">Discount %</th>
            <th className="text-left px-4 py-2">Items</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((c) => (
            <tr key={c.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">
                <Link to={`/contracts/${c.id}`} className="text-blue-600 hover:underline">{c.contractNumber}</Link>
              </td>
              <td className="px-4 py-2">{c.contractName}</td>
              <td className="px-4 py-2">{c.customerName}</td>
              <td className="px-4 py-2 text-xs">{c.startDate} â†’ {c.endDate}</td>
              <td className="px-4 py-2">{c.volumeDiscountPercentage}</td>
              <td className="px-4 py-2">{c.itemCount}</td>
              <td className="px-4 py-2"><StatusBadge status={c.status} /></td>
              <td className="px-4 py-2 text-right">
                <Link to={`/contracts/${c.id}`} className="text-blue-600 hover:underline">View</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}