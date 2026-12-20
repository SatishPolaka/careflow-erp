import type { PoSummaryCounts } from "../../types/purchasing";

export default function PoSummaryCards({ data }: { data?: PoSummaryCounts }) {
  const v = (n?: number) => n ?? 0;
  const card = (label: string, value: number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-7 gap-3 mb-6">
      {card("Total", v(data?.total), "text-slate-900")}
      {card("Draft", v(data?.draft), "text-slate-600")}
      {card("Approved", v(data?.approved), "text-blue-600")}
      {card("Ordered", v(data?.ordered), "text-indigo-600")}
      {card("Partial", v(data?.partiallyReceived), "text-amber-600")}
      {card("Received", v(data?.received), "text-emerald-600")}
      {card("Suppliers", v(data?.supplierCount), "text-slate-600")}
    </div>
  );
}