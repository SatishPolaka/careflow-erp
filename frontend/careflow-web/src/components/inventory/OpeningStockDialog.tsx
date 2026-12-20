import { useState } from "react";
import { useRecordOpening } from "../../hooks/useInventoryMutations";
import { useProducts } from "../../hooks/useProducts";
import type { Warehouse } from "../../types/inventory";

interface Props {
  open: boolean;
  onClose: () => void;
  warehouses: Warehouse[];
}

export default function OpeningStockDialog({ open, onClose, warehouses }: Props) {
  const { data: productsPage } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = productsPage?.content ?? [];

  const [productId, setProductId] = useState(0);
  const [warehouseId, setWarehouseId] = useState(0);
  const [quantity, setQuantity] = useState(0);
  const [reorderLevel, setReorderLevel] = useState(0);
  const [remarks, setRemarks] = useState("");

  const mut = useRecordOpening();

  if (!open) return null;

  const valid = productId > 0 && warehouseId > 0 && quantity >= 0;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">Record Opening Stock</h3>
        <select value={productId} onChange={(e) => setProductId(Number(e.target.value))}
          className="w-full border rounded px-3 py-1.5 text-sm">
          <option value={0}>Select product...</option>
          {products.map((p) => (
            <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName}</option>
          ))}
        </select>
        <select value={warehouseId} onChange={(e) => setWarehouseId(Number(e.target.value))}
          className="w-full border rounded px-3 py-1.5 text-sm">
          <option value={0}>Select warehouse...</option>
          {warehouses.map((w) => (
            <option key={w.id} value={w.id}>{w.warehouseCode} â€” {w.warehouseName}</option>
          ))}
        </select>
        <input type="number" min={0} placeholder="Quantity" value={quantity}
          onChange={(e) => setQuantity(Number(e.target.value))}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input type="number" min={0} placeholder="Reorder Level" value={reorderLevel}
          onChange={(e) => setReorderLevel(Number(e.target.value))}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        {mut.isError && (
          <div className="text-xs text-red-600">
            {(mut.error as any)?.response?.data?.message ?? "Failed to record stock"}
          </div>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={!valid || mut.isPending}
            onClick={() => mut.mutate(
              { productId, warehouseId, quantity, reorderLevel, remarks, createdBy: 1 },
              { onSuccess: () => { onClose(); setProductId(0); setWarehouseId(0); setQuantity(0); setReorderLevel(0); setRemarks(""); } }
            )}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Save"}
          </button>
        </div>
      </div>
    </div>
  );
}