import type { BillingSummaryCounts } from "../../types/billing";

export default function BillingSummaryCards({ data }: { data?: BillingSummaryCounts }) {
  const v = (n?: number) => n ?? 0;
  const m = (n?: number) => (n ?? 0).toLocaleString();
  const card = (label: string, value: string | number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-4 gap-4 mb-4">
      {card("Total Invoices", v(data?.totalInvoices), "text-slate-900")}
      {card("Issued", v(data?.issued), "text-blue-600")}
      {card("Partially Paid", v(data?.partiallyPaid), "text-amber-600")}
      {card("Paid", v(data?.paid), "text-emerald-600")}
    </div>
  );
}

export function BillingAmountCards({ data }: { data?: BillingSummaryCounts }) {
  const m = (n?: number) => "â‚¹ " + (n ?? 0).toLocaleString();
  return (
    <div className="grid grid-cols-3 gap-4 mb-6">
      <div className="bg-white rounded-lg border p-4">
        <div className="text-xs uppercase text-slate-500">Total Amount</div>
        <div className="text-xl font-semibold mt-1 text-slate-900">{m(data?.totalAmount)}</div>
      </div>
      <div className="bg-white rounded-lg border p-4">
        <div className="text-xs uppercase text-slate-500">Total Paid</div>
        <div className="text-xl font-semibold mt-1 text-emerald-600">{m(data?.totalPaid)}</div>
      </div>
      <div className="bg-white rounded-lg border p-4">
        <div className="text-xs uppercase text-slate-500">Outstanding</div>
        <div className="text-xl font-semibold mt-1 text-red-600">{m(data?.totalOutstanding)}</div>
      </div>
    </div>
  );
}