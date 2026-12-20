import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import { usePriceRule, usePriceHistory } from "../../hooks/usePricing";
import { useChangePriceRuleStatus } from "../../hooks/usePricingMutations";

export default function PriceRuleDetailPage() {
  const { id } = useParams();
  const ruleId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = usePriceRule(ruleId);
  const { data: history = [] } = usePriceHistory(ruleId);
  const statusMut = useChangePriceRuleStatus(ruleId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Rule not found.</div>;

  return (
    <div>
      <PageHeader
        title={data.ruleCode}
        subtitle={`${data.productCode} â€” ${data.productName}`}
        actions={
          <>
            <button
              onClick={() => statusMut.mutate(!data.isActive)}
              disabled={statusMut.isPending}
              className="px-3 py-2 text-sm border rounded">
              {data.isActive ? "Deactivate" : "Activate"}
            </button>
            <button onClick={() => nav(`/pricing/${ruleId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            <Link to="/pricing" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.isActive ? "ACTIVE" : "INACTIVE"} /></div>
        <div><span className="text-slate-500">Price Book: </span>{data.priceBookCode}</div>
        <div><span className="text-slate-500">Product: </span>{data.productName}</div>
        <div><span className="text-slate-500">Customer: </span>{data.customerId ?? "All"}</div>
        <div><span className="text-slate-500">Unit Price: </span>{data.unitPrice.toLocaleString()}</div>
        <div><span className="text-slate-500">Discount: </span>{data.discountPercentage}%</div>
        <div><span className="text-slate-500">Effective From: </span>{data.effectiveFrom}</div>
        <div><span className="text-slate-500">Effective To: </span>{data.effectiveTo ?? "Open-ended"}</div>
      </div>

      <div className="bg-white border rounded-lg">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Price History ({history.length})</div>
        {history.length === 0 ? (
          <div className="p-4 text-sm text-slate-500">No history yet.</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Date</th>
                <th className="text-left px-4 py-2">Old Price</th>
                <th className="text-left px-4 py-2">New Price</th>
                <th className="text-left px-4 py-2">Old Disc</th>
                <th className="text-left px-4 py-2">New Disc</th>
                <th className="text-left px-4 py-2">Reason</th>
              </tr>
            </thead>
            <tbody>
              {history.map((h) => (
                <tr key={h.id} className="border-t">
                  <td className="px-4 py-2 text-xs">{new Date(h.changedAt).toLocaleString()}</td>
                  <td className="px-4 py-2">{h.oldUnitPrice ?? "â€”"}</td>
                  <td className="px-4 py-2">{h.newUnitPrice ?? "â€”"}</td>
                  <td className="px-4 py-2">{h.oldDiscount ?? "â€”"}</td>
                  <td className="px-4 py-2">{h.newDiscount ?? "â€”"}</td>
                  <td className="px-4 py-2">{h.reason ?? "â€”"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}