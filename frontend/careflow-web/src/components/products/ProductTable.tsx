import { Link } from "react-router-dom";
import type { ProductSummary } from "../../types/product";
import StatusBadge from "../common/StatusBadge";

export default function ProductTable({ rows }: { rows: ProductSummary[] }) {
  return (
    <div className="overflow-x-auto bg-white border rounded-lg">
      <table className="w-full text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-4 py-2">Product #</th>
            <th className="text-left px-4 py-2">Name</th>
            <th className="text-left px-4 py-2">Category</th>
            <th className="text-left px-4 py-2">UoM</th>
            <th className="text-left px-4 py-2">List Price</th>
            <th className="text-left px-4 py-2">Currency</th>
            <th className="text-left px-4 py-2">Status</th>
            <th className="text-right px-4 py-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((p) => (
            <tr key={p.id} className="border-t hover:bg-slate-50">
              <td className="px-4 py-2 font-mono">{p.productCode}</td>
              <td className="px-4 py-2">
                <Link to={`/products/${p.id}`} className="text-blue-600 hover:underline">{p.productName}</Link>
              </td>
              <td className="px-4 py-2">{p.category.categoryName}</td>
              <td className="px-4 py-2">{p.uom.uomCode}</td>
              <td className="px-4 py-2">{p.listPrice.toLocaleString()}</td>
              <td className="px-4 py-2">{p.currency.currencyCode}</td>
              <td className="px-4 py-2"><StatusBadge status={p.productStatus} /></td>
              <td className="px-4 py-2 text-right space-x-3">
                <Link to={`/products/${p.id}`} className="text-blue-600 hover:underline">View</Link>
                <Link to={`/products/${p.id}/edit`} className="text-slate-600 hover:underline">Edit</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}