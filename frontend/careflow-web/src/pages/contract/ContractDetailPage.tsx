import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import ContractStatusDialog from "../../components/contract/ContractStatusDialog";
import { useContract } from "../../hooks/useContracts";

export default function ContractDetailPage() {
  const { id } = useParams();
  const contractId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useContract(contractId);
  const [statusOpen, setStatusOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Contract not found.</div>;

  const canEdit = data.status === "DRAFT";
  const canChangeStatus = data.status === "DRAFT" || data.status === "ACTIVE";

  return (
    <div>
      <PageHeader
        title={data.contractNumber}
        subtitle={`${data.contractName} Â· ${data.customerName}`}
        actions={
          <>
            {canChangeStatus && (
              <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            )}
            {canEdit && (
              <button onClick={() => nav(`/contracts/${contractId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            )}
            <Link to="/contracts" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.status} /></div>
        <div><span className="text-slate-500">Customer: </span>{data.customerName}</div>
        <div><span className="text-slate-500">Start Date: </span>{data.startDate}</div>
        <div><span className="text-slate-500">End Date: </span>{data.endDate}</div>
        <div><span className="text-slate-500">Volume Discount: </span>{data.volumeDiscountPercentage}%</div>
        <div><span className="text-slate-500">Min Order Value: </span>{data.minOrderValue.toLocaleString()}</div>
        <div><span className="text-slate-500">Payment Terms: </span>{data.paymentTerms ?? "â€”"}</div>
        <div><span className="text-slate-500">Created: </span>{new Date(data.createdAt).toLocaleString()}</div>
        <div className="col-span-2"><span className="text-slate-500">Notes: </span>{data.notes ?? "â€”"}</div>
      </div>

      <div className="bg-white border rounded-lg overflow-hidden mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Contract Items ({data.items.length})</div>
        {data.items.length === 0 ? (
          <div className="p-4 text-sm text-slate-500">No items on this contract (flat discount applies).</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Product</th>
                <th className="text-left px-4 py-2">Unit Price</th>
                <th className="text-left px-4 py-2">Max Quantity</th>
              </tr>
            </thead>
            <tbody>
              {data.items.map((i) => (
                <tr key={i.id} className="border-t">
                  <td className="px-4 py-2">
                    <div className="font-mono text-xs text-slate-500">{i.productCode}</div>
                    <div>{i.productName}</div>
                  </td>
                  <td className="px-4 py-2">{i.unitPrice.toLocaleString()}</td>
                  <td className="px-4 py-2">{i.maxQuantity ?? "Unlimited"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <div className="bg-white border rounded-lg">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Status History</div>
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-4 py-2">From</th>
              <th className="text-left px-4 py-2">To</th>
              <th className="text-left px-4 py-2">Remarks</th>
              <th className="text-left px-4 py-2">Changed At</th>
            </tr>
          </thead>
          <tbody>
            {data.statusHistory.map((h) => (
              <tr key={h.id} className="border-t">
                <td className="px-4 py-2">{h.fromStatus ?? "â€”"}</td>
                <td className="px-4 py-2">{h.toStatus}</td>
                <td className="px-4 py-2">{h.remarks ?? "â€”"}</td>
                <td className="px-4 py-2">{new Date(h.changedAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <ContractStatusDialog contractId={contractId} currentStatus={data.status} open={statusOpen} onClose={() => setStatusOpen(false)} />
    </div>
  );
}