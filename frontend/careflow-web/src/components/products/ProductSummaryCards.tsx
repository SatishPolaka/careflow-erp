export default function ProductSummaryCards({ total, active, inactive, discontinued }: {
  total: number; active: number; inactive: number; discontinued: number;
}) {
  const card = (label: string, value: number, color: string) => (
    <div className="bg-white rounded-lg border p-4">
      <div className="text-xs uppercase text-slate-500">{label}</div>
      <div className={`text-2xl font-semibold mt-1 ${color}`}>{value}</div>
    </div>
  );
  return (
    <div className="grid grid-cols-4 gap-4 mb-6">
      {card("Total Products", total, "text-slate-900")}
      {card("Active", active, "text-emerald-600")}
      {card("Inactive", inactive, "text-slate-600")}
      {card("Discontinued", discontinued, "text-red-600")}
    </div>
  );
}