import { useState } from "react";
import { useChangeProductStatus } from "../../hooks/useProductMutations";

export default function ProductStatusDialog({
  productId, currentStatus, open, onClose,
}: { productId: number; currentStatus: string; open: boolean; onClose: () => void; }) {
  const [status, setStatus] = useState(currentStatus);
  const mut = useChangeProductStatus(productId);
  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-sm space-y-4">
        <h3 className="font-semibold">Change Product Status</h3>
        <select className="w-full border rounded px-3 py-1.5 text-sm"
          value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="ACTIVE">ACTIVE</option>
          <option value="INACTIVE">INACTIVE</option>
          <option value="DISCONTINUED">DISCONTINUED</option>
        </select>
        <div className="flex justify-end gap-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button onClick={() => mut.mutate(status, { onSuccess: onClose })} disabled={mut.isPending}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Updating..." : "Update"}
          </button>
        </div>
      </div>
    </div>
  );
}