import type { OrderSummaryCounts } from "../../types/order";

export default function OrderSummaryCards({ data }: { data?: OrderSummaryCounts }) {
  const v = (n?: number) => n ?? 0;
  const card = (label: string, value: number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-6 gap-3 mb-6">
      {card("Total", v(data?.total), "text-slate-900")}
      {card("Draft", v(data?.draft), "text-slate-600")}
      {card("Confirmed", v(data?.confirmed), "text-blue-600")}
      {card("Processing", v(data?.processing), "text-indigo-600")}
      {card("Shipped", v(data?.shipped), "text-emerald-600")}
      {card("Delivered", v(data?.delivered), "text-green-700")}
    </div>
  );
}