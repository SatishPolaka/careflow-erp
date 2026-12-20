import { useState, useEffect } from "react";
import { useRecordPayment } from "../../hooks/useBillingMutations";

export default function PaymentDialog({ invoiceId, balanceDue, open, onClose }: {
  invoiceId: number; balanceDue: number; open: boolean; onClose: () => void;
}) {
  const [paymentDate, setPaymentDate] = useState(new Date().toISOString().slice(0, 10));
  const [amount, setAmount] = useState(balanceDue);
  const [method, setMethod] = useState("UPI");
  const [referenceNo, setReferenceNo] = useState("");
  const [remarks, setRemarks] = useState("");
  const mut = useRecordPayment(invoiceId);

  useEffect(() => { setAmount(balanceDue); }, [balanceDue, invoiceId]);

  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">Record Payment</h3>
        <div className="text-xs text-slate-500">Balance due: {balanceDue.toLocaleString()}</div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Payment Date</label>
          <input type="date" value={paymentDate} onChange={(e) => setPaymentDate(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Amount</label>
          <input type="number" step="0.01" min={0.01} max={balanceDue}
            value={amount} onChange={(e) => setAmount(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Method</label>
          <select value={method} onChange={(e) => setMethod(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm">
            <option>CASH</option><option>BANK</option><option>CARD</option>
            <option>UPI</option><option>CHEQUE</option><option>OTHER</option>
          </select>
        </div>
        <input placeholder="Reference No" value={referenceNo} onChange={(e) => setReferenceNo(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        {mut.isError && (
          <div className="text-xs text-red-600">
            {(mut.error as any)?.response?.data?.message ?? "Payment failed"}
          </div>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={amount <= 0 || amount > balanceDue || mut.isPending}
            onClick={() => mut.mutate({ paymentDate, amount, method, referenceNo, remarks, createdBy: 1 }, { onSuccess: onClose })}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Record Payment"}
          </button>
        </div>
      </div>
    </div>
  );
}