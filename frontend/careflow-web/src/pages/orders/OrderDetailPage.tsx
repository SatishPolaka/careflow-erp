import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import OrderStatusDialog from "../../components/orders/OrderStatusDialog";
import { useOrder } from "../../hooks/useOrder";

export default function OrderDetailPage() {
  const { id } = useParams();
  const orderId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useOrder(orderId);
  const [statusOpen, setStatusOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Order not found.</div>;

  return (
    <div>
      <PageHeader
        title={data.orderNumber}
        subtitle={`${data.customerName} Â· ${data.orderDate}`}
        actions={
          <>
            <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            {data.status === "DRAFT" && (
              <button onClick={() => nav(`/orders/${orderId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            )}
            <Link to="/orders" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.status} /></div>
        <div><span className="text-slate-500">Customer: </span>{data.customerName} (ID {data.customerId})</div>
        <div><span className="text-slate-500">Order Date: </span>{data.orderDate}</div>
        <div><span className="text-slate-500">Expected Delivery: </span>{data.expectedDeliveryDate ?? "â€”"}</div>
        <div><span className="text-slate-500">Currency: </span>{data.currencyCode}</div>
        <div><span className="text-slate-500">Created: </span>{new Date(data.createdAt).toLocaleString()}</div>
        <div className="col-span-2"><span className="text-slate-500">Notes: </span>{data.notes ?? "â€”"}</div>
      </div>

      <div className="bg-white border rounded-lg overflow-hidden mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Order Items</div>
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-4 py-2">Product</th>
              <th className="text-left px-4 py-2">UoM</th>
              <th className="text-left px-4 py-2">Qty</th>
              <th className="text-left px-4 py-2">Unit Price</th>
              <th className="text-left px-4 py-2">Tax %</th>
              <th className="text-left px-4 py-2">Disc %</th>
              <th className="text-left px-4 py-2">Line Subtotal</th>
              <th className="text-left px-4 py-2">Line Discount</th>
              <th className="text-left px-4 py-2">Line Tax</th>
              <th className="text-left px-4 py-2">Line Total</th>
            </tr>
          </thead>
          <tbody>
            {data.items.map((it) => (
              <tr key={it.id} className="border-t">
                <td className="px-4 py-2">
                  <div className="font-mono text-xs text-slate-500">{it.productCode}</div>
                  <div>{it.productName}</div>
                </td>
                <td className="px-4 py-2">{it.uomCode ?? "â€”"}</td>
                <td className="px-4 py-2">{it.quantity}</td>
                <td className="px-4 py-2">{it.unitPrice.toLocaleString()}</td>
                <td className="px-4 py-2">{it.taxPercentage}</td>
                <td className="px-4 py-2">{it.discountPercentage}</td>
                <td className="px-4 py-2">{it.lineSubtotal.toLocaleString()}</td>
                <td className="px-4 py-2">{it.lineDiscount.toLocaleString()}</td>
                <td className="px-4 py-2">{it.lineTax.toLocaleString()}</td>
                <td className="px-4 py-2 font-medium">{it.lineTotal.toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="bg-white border rounded-lg p-4 grid grid-cols-4 gap-4 text-sm">
        <div><div className="text-slate-500">Subtotal</div><div className="text-lg">{data.subtotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Discount</div><div className="text-lg">- {data.discountTotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Tax</div><div className="text-lg">{data.taxTotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Grand Total</div><div className="text-xl font-semibold">{data.grandTotal.toLocaleString()}</div></div>
      </div>

      <div className="bg-white border rounded-lg mt-6">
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

      <OrderStatusDialog
        orderId={orderId}
        currentStatus={data.status}
        open={statusOpen}
        onClose={() => setStatusOpen(false)}
      />
    </div>
  );
}