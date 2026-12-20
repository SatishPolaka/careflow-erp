import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import PoStatusDialog from "../../components/purchasing/PoStatusDialog";
import ReceiptDialog from "../../components/purchasing/ReceiptDialog";
import { usePo, useReceipts } from "../../hooks/usePurchasing";

export default function PoDetailPage() {
  const { id } = useParams();
  const poId = Number(id);
  const nav = useNavigate();
  const { data: po, isLoading } = usePo(poId);
  const { data: receipts = [] } = useReceipts(poId);
  const [statusOpen, setStatusOpen] = useState(false);
  const [receiptOpen, setReceiptOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!po) return <div className="text-red-600">Purchase order not found.</div>;

  const canReceive = po.status === "ORDERED" || po.status === "PARTIALLY_RECEIVED";

  return (
    <div>
      <PageHeader
        title={po.poNumber}
        subtitle={`${po.supplierName} Â· ${po.orderDate}`}
        actions={
          <>
            {canReceive && (
              <button onClick={() => setReceiptOpen(true)} className="px-3 py-2 text-sm bg-emerald-600 text-white rounded">+ Record Receipt</button>
            )}
            <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            <Link to="/purchasing" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={po.status} /></div>
        <div><span className="text-slate-500">Supplier: </span>{po.supplierName} (ID {po.supplierId})</div>
        <div><span className="text-slate-500">Order Date: </span>{po.orderDate}</div>
        <div><span className="text-slate-500">Expected Delivery: </span>{po.expectedDeliveryDate ?? "â€”"}</div>
        <div><span className="text-slate-500">Currency: </span>{po.currencyCode}</div>
        <div><span className="text-slate-500">Created: </span>{new Date(po.createdAt).toLocaleString()}</div>
        <div className="col-span-2"><span className="text-slate-500">Notes: </span>{po.notes ?? "â€”"}</div>
      </div>

      <div className="bg-white border rounded-lg overflow-hidden mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">PO Items</div>
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-4 py-2">Product</th>
              <th className="text-left px-4 py-2">Ordered</th>
              <th className="text-left px-4 py-2">Received</th>
              <th className="text-left px-4 py-2">Unit Cost</th>
              <th className="text-left px-4 py-2">Tax %</th>
              <th className="text-left px-4 py-2">Line Subtotal</th>
              <th className="text-left px-4 py-2">Line Tax</th>
              <th className="text-left px-4 py-2">Line Total</th>
            </tr>
          </thead>
          <tbody>
            {po.items.map((i) => (
              <tr key={i.id} className="border-t">
                <td className="px-4 py-2">
                  <div className="font-mono text-xs text-slate-500">{i.productCode}</div>
                  <div>{i.productName}</div>
                </td>
                <td className="px-4 py-2">{i.quantityOrdered}</td>
                <td className="px-4 py-2">{i.quantityReceived}</td>
                <td className="px-4 py-2">{i.unitCost.toLocaleString()}</td>
                <td className="px-4 py-2">{i.taxPercentage}</td>
                <td className="px-4 py-2">{i.lineSubtotal.toLocaleString()}</td>
                <td className="px-4 py-2">{i.lineTax.toLocaleString()}</td>
                <td className="px-4 py-2 font-medium">{i.lineTotal.toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="bg-white border rounded-lg p-4 grid grid-cols-3 gap-4 text-sm mb-6">
        <div><div className="text-slate-500">Subtotal</div><div className="text-lg">{po.subtotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Tax</div><div className="text-lg">{po.taxTotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Grand Total</div><div className="text-xl font-semibold">{po.grandTotal.toLocaleString()}</div></div>
      </div>

      <div className="bg-white border rounded-lg mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Goods Receipts ({receipts.length})</div>
        {receipts.length === 0 ? (
          <div className="p-4 text-sm text-slate-500">No receipts recorded yet.</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">GR #</th>
                <th className="text-left px-4 py-2">Warehouse</th>
                <th className="text-left px-4 py-2">Date</th>
                <th className="text-left px-4 py-2">Remarks</th>
              </tr>
            </thead>
            <tbody>
              {receipts.map((r) => (
                <tr key={r.id} className="border-t">
                  <td className="px-4 py-2 font-mono">{r.grNumber}</td>
                  <td className="px-4 py-2">{r.warehouseCode}</td>
                  <td className="px-4 py-2">{r.receivedDate}</td>
                  <td className="px-4 py-2">{r.remarks ?? "â€”"}</td>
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
            {po.statusHistory.map((h) => (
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

      <PoStatusDialog poId={poId} currentStatus={po.status} open={statusOpen} onClose={() => setStatusOpen(false)} />
      {receiptOpen && <ReceiptDialog po={po} onClose={() => setReceiptOpen(false)} />}
    </div>
  );
}