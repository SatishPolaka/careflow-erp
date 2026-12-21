import type { ContractSummaryCounts } from "../../types/contract";

export default function ContractSummaryCards({ data }: { data?: ContractSummaryCounts }) {
  const card = (label: string, value: string | number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-5 gap-4 mb-6">
      {card("Total Contracts", data?.totalContracts ?? 0, "text-slate-900")}
      {card("Draft", data?.draft ?? 0, "text-slate-600")}
      {card("Active", data?.active ?? 0, "text-emerald-600")}
      {card("Expired", data?.expired ?? 0, "text-amber-600")}
      {card("Avg Active Disc %", data?.activeDiscountAvg ?? 0, "text-blue-600")}
    </div>
  );
}