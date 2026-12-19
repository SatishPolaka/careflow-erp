interface Props {
  search: string; status: string;
  onChange: (patch: { search?: string; status?: string }) => void;
  onReset: () => void;
}

export default function ProductFilters({ search, status, onChange, onReset }: Props) {
  return (
    <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
      <div className="flex-1 min-w-[220px]">
        <label className="block text-xs text-slate-500 mb-1">Search</label>
        <input className="w-full border rounded px-3 py-1.5 text-sm"
          placeholder="Name, product code, SKU..."
          value={search} onChange={(e) => onChange({ search: e.target.value })} />
      </div>
      <div>
        <label className="block text-xs text-slate-500 mb-1">Status</label>
        <select className="border rounded px-3 py-1.5 text-sm"
          value={status} onChange={(e) => onChange({ status: e.target.value })}>
          <option value="">All</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
          <option value="DISCONTINUED">Discontinued</option>
        </select>
      </div>
      <button onClick={onReset} className="text-sm text-slate-600 underline">Reset</button>
    </div>
  );
}