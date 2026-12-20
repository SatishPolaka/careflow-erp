import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import InvoiceStatusDialog from "../../components/billing/InvoiceStatusDialog";
import PaymentDialog from "../../components/billing/PaymentDialog";
import { useInvoice } from "../../hooks/useBilling";

export default function InvoiceDetailPage() {
  const { id } = useParams();
  const invoiceId = Number(id);
  const { data: inv, isLoading } = useInvoice(invoiceId);
  const [statusOpen, setStatusOpen] = useState(false);
  const [paymentOpen, setPaymentOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!inv) return <div className="text-red-600">Invoice not found.</div>;

  const canPay = (inv.status === "ISSUED" || inv.status === "PARTIALLY_PAID") && inv.balanceDue > 0;
  const canChangeStatus = inv.status === "DRAFT" || inv.status === "ISSUED";

  return (
    <div>
      <PageHeader
        title={inv.invoiceNumber}
        subtitle={`${inv.customerName} Â· ${inv.invoiceDate}${inv.orderNumber ? " Â· Order " + inv.orderNumber : ""}`}
        actions={
          <>
            {canPay && (
              <button onClick={() => setPaymentOpen(true)}
                className="px-3 py-2 text-sm bg-emerald-600 text-white rounded">+ Record Payment</button>
            )}
            {canChangeStatus && (
              <button onClick={() => setStatusOpen(true)}
                className="px-3 py-2 text-sm border rounded">Change Status</button>
            )}
            <Link to="/billing" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={inv.status} /></div>
        <div><span className="text-slate-500">Currency: </span>{inv.currencyCode}</div>
        <div><span className="text-slate-500">Customer: </span>{inv.customerName}</div>
        <div><span className="text-slate-500">Order: </span>{inv.orderNumber ?? "â€”"}</div>
        <div><span className="text-slate-500">Invoice Date: </span>{inv.invoiceDate}</div>
        <div><span className="text-slate-500">Due Date: </span>{inv.dueDate ?? "â€”"}</div>
        <div className="col-span-2"><span className="text-slate-500">Notes: </span>{inv.notes ?? "â€”"}</div>
      </div>

      <div className="bg-white border rounded-lg overflow-hidden mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Items</div>
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-4 py-2">Product</th>
              <th className="text-left px-4 py-2">Qty</th>
              <th className="text-left px-4 py-2">Unit Price</th>
              <th className="text-left px-4 py-2">Tax %</th>
              <th className="text-left px-4 py-2">Disc %</th>
              <th className="text-left px-4 py-2">Line Subtotal</th>
              <th className="text-left px-4 py-2">Line Tax</th>
              <th className="text-left px-4 py-2">Line Total</th>
            </tr>
          </thead>
          <tbody>
            {inv.items.map((i) => (
              <tr key={i.id} className="border-t">
                <td className="px-4 py-2">
                  <div className="font-mono text-xs text-slate-500">{i.productCode}</div>
                  <div>{i.productName}</div>
                </td>
                <td className="px-4 py-2">{i.quantity}</td>
                <td className="px-4 py-2">{i.unitPrice.toLocaleString()}</td>
                <td className="px-4 py-2">{i.taxPercentage}</td>
                <td className="px-4 py-2">{i.discountPercentage}</td>
                <td className="px-4 py-2">{i.lineSubtotal.toLocaleString()}</td>
                <td className="px-4 py-2">{i.lineTax.toLocaleString()}</td>
                <td className="px-4 py-2 font-medium">{i.lineTotal.toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="bg-white border rounded-lg p-4 grid grid-cols-4 gap-4 text-sm mb-6">
        <div><div className="text-slate-500">Subtotal</div><div className="text-lg">{inv.subtotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Discount</div><div className="text-lg">- {inv.discountTotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Tax</div><div className="text-lg">{inv.taxTotal.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Grand Total</div><div className="text-xl font-semibold">{inv.grandTotal.toLocaleString()}</div></div>
      </div>

      <div className="bg-white border rounded-lg p-4 grid grid-cols-3 gap-4 text-sm mb-6">
        <div><div className="text-slate-500">Amount Paid</div><div className="text-lg text-emerald-600">{inv.amountPaid.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Balance Due</div><div className="text-lg text-red-600 font-semibold">{inv.balanceDue.toLocaleString()}</div></div>
        <div><div className="text-slate-500">Status</div><StatusBadge status={inv.status} /></div>
      </div>

      <div className="bg-white border rounded-lg mb-6">
        <div className="px-4 py-2 bg-slate-50 text-sm font-medium">Payments ({inv.payments.length})</div>
        {inv.payments.length === 0 ? (
          <div className="p-4 text-sm text-slate-500">No payments recorded yet.</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Receipt #</th>
                <th className="text-left px-4 py-2">Date</th>
                <th className="text-left px-4 py-2">Amount</th>
                <th className="text-left px-4 py-2">Method</th>
                <th className="text-left px-4 py-2">Reference</th>
                <th className="text-left px-4 py-2">Remarks</th>
              </tr>
            </thead>
            <tbody>
              {inv.payments.map((p) => (
                <tr key={p.id} className="border-t">
                  <td className="px-4 py-2 font-mono">{p.paymentReceiptNumber}</td>
                  <td className="px-4 py-2">{p.paymentDate}</td>
                  <td className="px-4 py-2 font-medium">{p.amount.toLocaleString()}</td>
                  <td className="px-4 py-2">{p.method}</td>
                  <td className="px-4 py-2">{p.referenceNo ?? "â€”"}</td>
                  <td className="px-4 py-2">{p.remarks ?? "â€”"}</td>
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
            {inv.statusHistory.map((h) => (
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

      <InvoiceStatusDialog invoiceId={invoiceId} currentStatus={inv.status} open={statusOpen} onClose={() => setStatusOpen(false)} />
      <PaymentDialog invoiceId={invoiceId} balanceDue={inv.balanceDue} open={paymentOpen} onClose={() => setPaymentOpen(false)} />
    </div>
  );
}