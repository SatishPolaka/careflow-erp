import { useState, useEffect } from "react";
import { useCustomers } from "../../hooks/useCustomers";
import { useProducts } from "../../hooks/useProducts";
import type { ContractDetail, CreateContractRequest } from "../../types/contract";

interface Props {
  initial?: ContractDetail;
  onSubmit: (values: CreateContractRequest) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

interface LineRow { productId: number; unitPrice: number; maxQuantity: number; }

export default function ContractForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const { data: custData } = useCustomers({ page: 0, size: 100, status: "ACTIVE" });
  const customers = custData?.content ?? [];

  const { data: prodData } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = prodData?.content ?? [];

  const [customerId, setCustomerId] = useState(initial?.customerId ?? 0);
  const [contractName, setContractName] = useState(initial?.contractName ?? "");
  const [startDate, setStartDate] = useState(initial?.startDate ?? new Date().toISOString().slice(0, 10));
  const [endDate, setEndDate] = useState(initial?.endDate ?? "");
  const [volumeDiscount, setVolumeDiscount] = useState(initial?.volumeDiscountPercentage ?? 0);
  const [minOrderValue, setMinOrderValue] = useState(initial?.minOrderValue ?? 0);
  const [paymentTerms, setPaymentTerms] = useState(initial?.paymentTerms ?? "");
  const [notes, setNotes] = useState(initial?.notes ?? "");
  const [lines, setLines] = useState<LineRow[]>(
    initial?.items?.map((i) => ({
      productId: i.productId, unitPrice: i.unitPrice, maxQuantity: i.maxQuantity ?? 0,
    })) ?? []
  );

  useEffect(() => {
    if (initial) {
      setCustomerId(initial.customerId);
      setContractName(initial.contractName);
      setStartDate(initial.startDate);
      setEndDate(initial.endDate);
      setVolumeDiscount(initial.volumeDiscountPercentage);
      setMinOrderValue(initial.minOrderValue);
      setPaymentTerms(initial.paymentTerms ?? "");
      setNotes(initial.notes ?? "");
    }
  }, [initial?.id]);

  const addLine = () => setLines((l) => [...l, { productId: 0, unitPrice: 0, maxQuantity: 0 }]);
  const removeLine = (idx: number) => setLines((l) => l.filter((_, i) => i !== idx));
  const updateLine = (idx: number, patch: Partial<LineRow>) =>
    setLines((l) => l.map((row, i) => (i === idx ? { ...row, ...patch } : row)));

  const valid = customerId > 0 && contractName && startDate && endDate;

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!valid) return;
    const customer = customers.find((c) => c.id === customerId);
    if (!customer) return;
    const items = lines
      .filter((l) => l.productId > 0 && l.unitPrice >= 0)
      .map((l) => ({
        productId: l.productId,
        unitPrice: l.unitPrice,
        maxQuantity: l.maxQuantity > 0 ? l.maxQuantity : undefined,
      }));
    onSubmit({
      customerId,
      customerName: customer.customerName,
      contractName,
      startDate,
      endDate,
      volumeDiscountPercentage: volumeDiscount,
      minOrderValue,
      paymentTerms: paymentTerms || undefined,
      notes: notes || undefined,
      createdBy: 1,
      items: items.length ? items : undefined,
    });
  };

  return (
    <form onSubmit={submit} className="bg-white border rounded-lg p-6 space-y-5 max-w-4xl">
      <h2 className="text-lg font-semibold">Contract Details</h2>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-xs text-slate-500 mb-1">Customer *</label>
          <select value={customerId} onChange={(e) => setCustomerId(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select customer...</option>
            {customers.map((c) => <option key={c.id} value={c.id}>{c.customerNumber} â€” {c.customerName}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Contract Name *</label>
          <input value={contractName} onChange={(e) => setContractName(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Start Date *</label>
          <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">End Date *</label>
          <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Volume Discount %</label>
          <input type="number" step="0.01" min={0} max={100} value={volumeDiscount}
            onChange={(e) => setVolumeDiscount(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Min Order Value</label>
          <input type="number" step="0.01" min={0} value={minOrderValue}
            onChange={(e) => setMinOrderValue(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Payment Terms</label>
          <input value={paymentTerms} onChange={(e) => setPaymentTerms(e.target.value)}
            placeholder="NET_30"
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Notes</label>
          <input value={notes} onChange={(e) => setNotes(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
      </div>

      <h2 className="text-lg font-semibold pt-2 border-t">Contract Items (optional)</h2>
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
              <label className="block text-xs text-slate-500 mb-1">Unit Price</label>
              <input type="number" step="0.01" min={0} value={line.unitPrice}
                onChange={(e) => updateLine(idx, { unitPrice: Number(e.target.value) })}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div className="col-span-2">
              <label className="block text-xs text-slate-500 mb-1">Max Qty</label>
              <input type="number" min={0} value={line.maxQuantity}
                onChange={(e) => updateLine(idx, { maxQuantity: Number(e.target.value) })}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div className="col-span-2 pb-1">
              <button type="button" onClick={() => removeLine(idx)}
                className="w-full px-2 py-1.5 text-xs border rounded text-red-600">Remove</button>
            </div>
          </div>
        ))}
        <button type="button" onClick={addLine} className="px-3 py-1.5 text-sm border rounded">+ Add Item</button>
      </div>

      <div className="flex justify-end gap-3 pt-2 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={!valid || submitting}
          className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Contract"}
        </button>
      </div>
    </form>
  );
}