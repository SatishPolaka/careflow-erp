interface Props {
  search: string;
  status: string;
  dateFrom: string;
  dateTo: string;
  onChange: (patch: { search?: string; status?: string; dateFrom?: string; dateTo?: string }) => void;
  onReset: () => void;
}

export default function OrderFilters({ search, status, dateFrom, dateTo, onChange, onReset }: Props) {
  return (
    <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
      <div className="flex-1 min-w-[200px]">
        <label className="block text-xs text-slate-500 mb-1">Search</label>
        <input className="w-full border rounded px-3 py-1.5 text-sm"
          placeholder="Order # or customer name..."
          value={search} onChange={(e) => onChange({ search: e.target.value })} />
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">Status</label>
        <select className="border rounded px-3 py-1.5 text-sm"
          value={status} onChange={(e) => onChange({ status: e.target.value })}>
          <option value="">All</option>
          <option value="DRAFT">Draft</option>
          <option value="CONFIRMED">Confirmed</option>
          <option value="PROCESSING">Processing</option>
          <option value="SHIPPED">Shipped</option>
          <option value="DELIVERED">Delivered</option>
          <option value="CANCELLED">Cancelled</option>
        </select>
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">From</label>
        <input type="date" className="border rounded px-3 py-1.5 text-sm"
          value={dateFrom} onChange={(e) => onChange({ dateFrom: e.target.value })} />
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">To</label>
        <input type="date" className="border rounded px-3 py-1.5 text-sm"
          value={dateTo} onChange={(e) => onChange({ dateTo: e.target.value })} />
      </div>
      <button onClick={onReset} className="text-sm text-slate-600 underline">Reset</button>
    </div>
  );
}