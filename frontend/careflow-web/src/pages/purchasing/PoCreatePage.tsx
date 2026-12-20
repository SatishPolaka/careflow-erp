import { useState } from "react";
import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import { useSuppliers } from "../../hooks/usePurchasing";
import { useProducts } from "../../hooks/useProducts";
import { useCreatePo } from "../../hooks/usePurchasingMutations";
import type { PoItemInput } from "../../types/purchasing";

interface LineRow { productId: number; quantityOrdered: number; unitCost: number; }

export default function PoCreatePage() {
  const nav = useNavigate();
  const { data: supData } = useSuppliers({ page: 0, size: 100 });
  const suppliers = supData?.content ?? [];

  const { data: prodData } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = prodData?.content ?? [];

  const [supplierId, setSupplierId] = useState(0);
  const [orderDate, setOrderDate] = useState(new Date().toISOString().slice(0, 10));
  const [expectedDeliveryDate, setExpectedDeliveryDate] = useState("");
  const [notes, setNotes] = useState("");
  const [lines, setLines] = useState<LineRow[]>([{ productId: 0, quantityOrdered: 1, unitCost: 0 }]);

  const mut = useCreatePo();

  const addLine = () => setLines((l) => [...l, { productId: 0, quantityOrdered: 1, unitCost: 0 }]);
  const removeLine = (idx: number) => setLines((l) => l.filter((_, i) => i !== idx));
  const updateLine = (idx: number, patch: Partial<LineRow>) =>
    setLines((l) => l.map((row, i) => (i === idx ? { ...row, ...patch } : row)));

  const valid = supplierId > 0 && orderDate && lines.length > 0 && lines.every((l) => l.productId > 0 && l.quantityOrdered > 0);

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!valid) return;
    mut.mutate({
      supplierId, orderDate,
      expectedDeliveryDate: expectedDeliveryDate || undefined,
      notes: notes || undefined,
      createdBy: 1,
      items: lines.map<PoItemInput>((l) => ({
        productId: l.productId,
        quantityOrdered: l.quantityOrdered,
        unitCost: l.unitCost > 0 ? l.unitCost : undefined,
      })),
    }, { onSuccess: (created) => nav(`/purchasing/${created.id}`) });
  };

  return (
    <div>
      <PageHeader title="Create Purchase Order" subtitle="New PO (DRAFT)" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create PO"}
        </div>
      )}
      <form onSubmit={submit} className="bg-white border rounded-lg p-6 space-y-6 max-w-4xl">
        <h2 className="text-lg font-semibold">PO Header</h2>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-xs text-slate-500 mb-1">Supplier *</label>
            <select value={supplierId} onChange={(e) => setSupplierId(Number(e.target.value))}
              className="w-full border rounded px-3 py-1.5 text-sm">
              <option value={0}>Select supplier...</option>
              {suppliers.map((s) => <option key={s.id} value={s.id}>{s.supplierNumber} â€” {s.supplierName}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs text-slate-500 mb-1">Order Date *</label>
            <input type="date" value={orderDate} onChange={(e) => setOrderDate(e.target.value)}
              className="w-full border rounded px-3 py-1.5 text-sm" />
          </div>
          <div>
            <label className="block text-xs text-slate-500 mb-1">Expected Delivery</label>
            <input type="date" value={expectedDeliveryDate} onChange={(e) => setExpectedDeliveryDate(e.target.value)}
              className="w-full border rounded px-3 py-1.5 text-sm" />
          </div>
          <div>
            <label className="block text-xs text-slate-500 mb-1">Notes</label>
            <input value={notes} onChange={(e) => setNotes(e.target.value)}
              className="w-full border rounded px-3 py-1.5 text-sm" maxLength={500} />
          </div>
        </div>

        <h2 className="text-lg font-semibold pt-2 border-t">PO Items</h2>
        <div className="space-y-2">
          {lines.map((line, idx) => (
            <div key={idx} className="grid grid-cols-12 gap-2 items-end">
              <div className="col-span-6">
                <label className="block text-xs text-slate-500 mb-1">Product</label>
                <select value={line.productId}
                  onChange={(e) => updateLine(idx, { productId: Number(e.target.value) })}
                  className="w-full border rounded px-3 py-1.5 text-sm">
                  <option value={0}>Select product...</option>
                  {products.map((p) => <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName}</option>)}
                </select>
              </div>
              <div className="col-span-2">
                <label className="block text-xs text-slate-500 mb-1">Qty</label>
                <input type="number" min={1} value={line.quantityOrdered}
                  onChange={(e) => updateLine(idx, { quantityOrdered: Number(e.target.value) })}
                  className="w-full border rounded px-3 py-1.5 text-sm" />
              </div>
              <div className="col-span-2">
                <label className="block text-xs text-slate-500 mb-1">Unit Cost</label>
                <input type="number" step="0.01" min={0} value={line.unitCost}
                  onChange={(e) => updateLine(idx, { unitCost: Number(e.target.value) })}
                  className="w-full border rounded px-3 py-1.5 text-sm" />
              </div>
              <div className="col-span-2 pb-1">
                <button type="button" onClick={() => removeLine(idx)} disabled={lines.length === 1}
                  className="w-full px-2 py-1.5 text-xs border rounded text-red-600 disabled:opacity-40">Remove</button>
              </div>
            </div>
          ))}
          <button type="button" onClick={addLine} className="px-3 py-1.5 text-sm border rounded">+ Add Line</button>
        </div>

        <div className="flex justify-end gap-3 pt-2 border-t">
          <button type="button" onClick={() => nav("/purchasing")} className="px-4 py-2 text-sm border rounded">Cancel</button>
          <button type="submit" disabled={!valid || mut.isPending}
            className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Save PO"}
          </button>
        </div>
      </form>
    </div>
  );
}