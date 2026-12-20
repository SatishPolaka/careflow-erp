import type { SupplierSummary } from "../../types/purchasing";
import StatusBadge from "../common/StatusBadge";

export default function SupplierTable({ rows }: { rows: SupplierSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Supplier #</th>
            <th className="text-left px-4 py-2">Name</th>
            <th className="text-left px-4 py-2">Email</th>
            <th className="text-left px-4 py-2">Phone</th>
            <th className="text-left px-4 py-2">Status</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((s) => (
            <tr key={s.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">{s.supplierNumber}</td>
              <td className="px-4 py-2">{s.supplierName}</td>
              <td className="px-4 py-2">{s.email ?? "â€”"}</td>
              <td className="px-4 py-2">{s.phone ?? "â€”"}</td>
              <td className="px-4 py-2"><StatusBadge status={s.status} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}