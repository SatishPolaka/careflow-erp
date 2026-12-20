import { useState } from "react";
import { useCreateWarehouse } from "../../hooks/useInventoryMutations";

export default function CreateWarehouseDialog({ open, onClose }: { open: boolean; onClose: () => void; }) {
  const [warehouseName, setWarehouseName] = useState("");
  const [city, setCity] = useState("");
  const [state, setState] = useState("");
  const [country, setCountry] = useState("India");
  const mut = useCreateWarehouse();

  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">New Warehouse</h3>
        <input placeholder="Warehouse Name *" value={warehouseName}
          onChange={(e) => setWarehouseName(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="City" value={city} onChange={(e) => setCity(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="State" value={state} onChange={(e) => setState(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Country" value={country} onChange={(e) => setCountry(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        {mut.isError && (
          <div className="text-xs text-red-600">
            {(mut.error as any)?.response?.data?.message ?? "Failed to create warehouse"}
          </div>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={!warehouseName || mut.isPending}
            onClick={() => mut.mutate({ warehouseName, city, state, country }, { onSuccess: () => { onClose(); setWarehouseName(""); setCity(""); setState(""); } })}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Save"}
          </button>
        </div>
      </div>
    </div>
  );
}