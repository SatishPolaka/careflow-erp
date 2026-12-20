import { useState, useEffect } from "react";
import { useRecordReceipt } from "../../hooks/usePurchasingMutations";
import { useWarehouses } from "../../hooks/useInventory";
import type { PoDetail } from "../../types/purchasing";

export default function ReceiptDialog({ po, onClose }: { po: PoDetail; onClose: () => void; }) {
  const { data: warehouses = [] } = useWarehouses(true);
  const mut = useRecordReceipt(po.id);

  const [warehouseId, setWarehouseId] = useState(0);
  const [receivedDate, setReceivedDate] = useState(new Date().toISOString().slice(0, 10));
  const [remarks, setRemarks] = useState("");
  const [qtyByItem, setQtyByItem] = useState<Record<number, number>>({});

  useEffect(() => {
    const initial: Record<number, number> = {};
    po.items.forEach((i) => {
      initial[i.id] = Math.max(0, i.quantityOrdered - i.quantityReceived);
    });
    setQtyByItem(initial);
  }, [po.id]);

  const anyQty = Object.values(qtyByItem).some((q) => q > 0);

  const submit = () => {
    const items = Object.entries(qtyByItem)
      .filter(([, q]) => q > 0)
      .map(([id, qty]) => ({ purchaseOrderItemId: Number(id), quantityReceived: qty }));
    if (!items.length || warehouseId <= 0) return;
    mut.mutate({ warehouseId, receivedDate, remarks, createdBy: 1, items }, { onSuccess: onClose });
  };

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-2xl space-y-3">
        <h3 className="font-semibold">Record Goods Receipt for {po.poNumber}</h3>
        <div className="grid grid-cols-2 gap-3">
          <select className="border rounded px-3 py-1.5 text-sm" value={warehouseId}
            onChange={(e) => setWarehouseId(Number(e.target.value))}>
            <option value={0}>Select warehouse...</option>
            {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseCode} â€” {w.warehouseName}</option>)}
          </select>
          <input type="date" className="border rounded px-3 py-1.5 text-sm"
            value={receivedDate} onChange={(e) => setReceivedDate(e.target.value)} />
        </div>
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <div className="border rounded max-h-72 overflow-y-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-3 py-2">Product</th>
                <th className="text-left px-3 py-2">Ordered</th>
                <th className="text-left px-3 py-2">Received</th>
                <th className="text-left px-3 py-2">Pending</th>
                <th className="text-left px-3 py-2">Receive Now</th>
              </tr>
            </thead>
            <tbody>
              {po.items.map((i) => {
                const pending = i.quantityOrdered - i.quantityReceived;
                return (
                  <tr key={i.id} className="border-t">
                    <td className="px-3 py-1.5">{i.productName}</td>
                    <td className="px-3 py-1.5">{i.quantityOrdered}</td>
                    <td className="px-3 py-1.5">{i.quantityReceived}</td>
                    <td className="px-3 py-1.5">{pending}</td>
                    <td className="px-3 py-1.5">
                      <input type="number" min={0} max={pending}
                        value={qtyByItem[i.id] ?? 0}
                        onChange={(e) => setQtyByItem({ ...qtyByItem, [i.id]: Math.min(pending, Math.max(0, Number(e.target.value))) })}
                        className="w-24 border rounded px-2 py-1 text-sm" />
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
        {mut.isError && <div className="text-xs text-red-600">{(mut.error as any)?.response?.data?.message ?? "Receipt failed"}</div>}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={!anyQty || warehouseId <= 0 || mut.isPending} onClick={submit}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Record Receipt"}
          </button>
        </div>
      </div>
    </div>
  );
}