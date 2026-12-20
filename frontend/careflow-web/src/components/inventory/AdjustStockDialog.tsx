import { useState, useEffect } from "react";
import { useAdjustStock } from "../../hooks/useInventoryMutations";
import type { StockBalance } from "../../types/inventory";

interface Props {
  row: StockBalance | null;
  onClose: () => void;
}

export default function AdjustStockDialog({ row, onClose }: Props) {
  const [delta, setDelta] = useState(0);
  const [remarks, setRemarks] = useState("");
  const mut = useAdjustStock();

  useEffect(() => { setDelta(0); setRemarks(""); }, [row]);

  if (!row) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-sm space-y-3">
        <h3 className="font-semibold">Adjust Stock</h3>
        <div className="text-xs text-slate-600">
          {row.productName} @ {row.warehouse.warehouseCode} â€” current: <b>{row.quantityOnHand}</b>
        </div>
        <input type="number" value={delta} onChange={(e) => setDelta(Number(e.target.value))}
          placeholder="Delta (positive or negative)"
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        {mut.isError && (
          <div className="text-xs text-red-600">
            {(mut.error as any)?.response?.data?.message ?? "Adjustment failed"}
          </div>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={delta === 0 || mut.isPending}
            onClick={() => mut.mutate(
              { productId: row.productId, warehouseId: row.warehouse.id, delta, remarks, createdBy: 1 },
              { onSuccess: onClose }
            )}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Apply"}
          </button>
        </div>
      </div>
    </div>
  );
}