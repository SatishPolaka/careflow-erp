import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useCustomers } from "../../hooks/useCustomers";
import { useProducts } from "../../hooks/useProducts";
import type { OrderDetail, CreateOrderRequest, CreateOrderItemInput } from "../../types/order";

interface Props {
  initial?: OrderDetail;
  onSubmit: (values: CreateOrderRequest) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

interface LineRow {
  productId: number;
  quantity: number;
  discountPercentage: number;
}

export default function OrderForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const nav = useNavigate();

  // Customer options
  const { data: customersPage } = useCustomers({ page: 0, size: 100, status: "ACTIVE" });
  const customerOptions = customersPage?.content ?? [];

  // Product options
  const { data: productsPage } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const productOptions = productsPage?.content ?? [];

  const [customerId, setCustomerId] = useState<number>(initial?.customerId ?? 0);
  const [orderDate, setOrderDate] = useState<string>(initial?.orderDate ?? new Date().toISOString().slice(0, 10));
  const [expectedDeliveryDate, setExpectedDeliveryDate] = useState<string>(initial?.expectedDeliveryDate ?? "");
  const [notes, setNotes] = useState<string>(initial?.notes ?? "");
  const [lines, setLines] = useState<LineRow[]>(
    initial?.items?.map((i) => ({
      productId: i.productId,
      quantity: i.quantity,
      discountPercentage: i.discountPercentage,
    })) ?? [{ productId: 0, quantity: 1, discountPercentage: 0 }]
  );

  const addLine = () => setLines((l) => [...l, { productId: 0, quantity: 1, discountPercentage: 0 }]);
  const removeLine = (idx: number) => setLines((l) => l.filter((_, i) => i !== idx));
  const updateLine = (idx: number, patch: Partial<LineRow>) =>
    setLines((l) => l.map((row, i) => (i === idx ? { ...row, ...patch } : row)));

  const valid = customerId > 0 && orderDate !== "" && lines.length > 0 && lines.every((l) => l.productId > 0 && l.quantity > 0);

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!valid) return;
    const payload: CreateOrderRequest = {
      customerId,
      orderDate,
      expectedDeliveryDate: expectedDeliveryDate || undefined,
      notes: notes || undefined,
      createdBy: 1,
      items: lines.map<CreateOrderItemInput>((l) => ({
        productId: l.productId,
        quantity: l.quantity,
        discountPercentage: l.discountPercentage,
      })),
    };
    onSubmit(payload);
  };

  return (
    <form onSubmit={submit} className="bg-white border rounded-lg p-6 space-y-6 max-w-4xl">
      <h2 className="text-lg font-semibold">Order Header</h2>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-xs text-slate-500 mb-1">Customer *</label>
          <select value={customerId} onChange={(e) => setCustomerId(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select customer...</option>
            {customerOptions.map((c) => (
              <option key={c.id} value={c.id}>{c.customerNumber} â€” {c.customerName}</option>
            ))}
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

      <h2 className="text-lg font-semibold pt-2 border-t">Order Items</h2>
      <div className="space-y-2">
        {lines.map((line, idx) => (
          <div key={idx} className="grid grid-cols-12 gap-2 items-end">
            <div className="col-span-6">
              <label className="block text-xs text-slate-500 mb-1">Product</label>
              <select value={line.productId}
                onChange={(e) => updateLine(idx, { productId: Number(e.target.value) })}
                className="w-full border rounded px-3 py-1.5 text-sm">
                <option value={0}>Select product...</option>
                {productOptions.map((p) => (
                  <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName} ({p.listPrice})</option>
                ))}
              </select>
            </div>
            <div className="col-span-2">
              <label className="block text-xs text-slate-500 mb-1">Qty</label>
              <input type="number" min={1} value={line.quantity}
                onChange={(e) => updateLine(idx, { quantity: Number(e.target.value) })}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div className="col-span-2">
              <label className="block text-xs text-slate-500 mb-1">Disc %</label>
              <input type="number" step="0.01" min={0} max={100} value={line.discountPercentage}
                onChange={(e) => updateLine(idx, { discountPercentage: Number(e.target.value) })}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div className="col-span-2 pb-1">
              <button type="button" onClick={() => removeLine(idx)} disabled={lines.length === 1}
                className="w-full px-2 py-1.5 text-xs border rounded text-red-600 disabled:opacity-40">
                Remove
              </button>
            </div>
          </div>
        ))}
        <button type="button" onClick={addLine}
          className="px-3 py-1.5 text-sm border rounded">+ Add Line</button>
      </div>

      <div className="flex justify-end gap-3 pt-2 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={!valid || submitting}
          className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Order"}
        </button>
      </div>
    </form>
  );
}