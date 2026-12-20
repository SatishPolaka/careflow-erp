import { Link } from "react-router-dom";
import type { PriceRule } from "../../types/pricing";
import StatusBadge from "../common/StatusBadge";

export default function PriceRuleTable({ rows }: { rows: PriceRule[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Rule #</th>
            <th className="text-left px-4 py-2">Product</th>
            <th className="text-left px-4 py-2">Book</th>
            <th className="text-left px-4 py-2">Customer</th>
            <th className="text-left px-4 py-2">Unit Price</th>
            <th className="text-left px-4 py-2">Discount %</th>
            <th className="text-left px-4 py-2">Effective</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">
                <Link to={`/pricing/${r.id}`} className="text-blue-600 hover:underline">{r.ruleCode}</Link>
              </td>
              <td className="px-4 py-2">
                <div className="font-mono text-xs text-slate-500">{r.productCode}</div>
                <div>{r.productName}</div>
              </td>
              <td className="px-4 py-2">{r.priceBookCode}</td>
              <td className="px-4 py-2">{r.customerId ?? "All"}</td>
              <td className="px-4 py-2">{r.unitPrice.toLocaleString()}</td>
              <td className="px-4 py-2">{r.discountPercentage}</td>
              <td className="px-4 py-2 text-xs">
                {r.effectiveFrom} â†’ {r.effectiveTo ?? "open"}
              </td>
              <td className="px-4 py-2">
                <StatusBadge status={r.isActive ? "ACTIVE" : "INACTIVE"} />
              </td>
              <td className="px-4 py-2 text-right">
                <Link to={`/pricing/${r.id}`} className="text-blue-600 hover:underline">View</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}