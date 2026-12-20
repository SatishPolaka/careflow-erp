import type { PricingSummaryCounts } from "../../types/pricing";

export default function PricingSummaryCards({ data }: { data?: PricingSummaryCounts }) {
  const card = (label: string, value: string | number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-4 gap-4 mb-6">
      {card("Price Books", data?.priceBookCount ?? 0, "text-slate-900")}
      {card("Active Rules", data?.activeRuleCount ?? 0, "text-emerald-600")}
      {card("Customer-Specific", data?.customerSpecificRuleCount ?? 0, "text-blue-600")}
      {card("Default Book", data?.defaultBookCode ?? "â€”", "text-indigo-600")}
    </div>
  );
}