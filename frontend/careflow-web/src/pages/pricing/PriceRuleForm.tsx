import { useState, useEffect } from "react";
import { useProducts } from "../../hooks/useProducts";
import { usePriceBooks } from "../../hooks/usePricing";
import type { PriceRule, PriceRuleRequest } from "../../types/pricing";

interface Props {
  initial?: PriceRule;
  onSubmit: (values: PriceRuleRequest) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

export default function PriceRuleForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const { data: books = [] } = usePriceBooks(false);
  const { data: prodData } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = prodData?.content ?? [];

  const [priceBookId, setPriceBookId] = useState(initial?.priceBookId ?? 0);
  const [productId, setProductId] = useState(initial?.productId ?? 0);
  const [customerId, setCustomerId] = useState<string>(initial?.customerId != null ? String(initial.customerId) : "");
  const [unitPrice, setUnitPrice] = useState(initial?.unitPrice ?? 0);
  const [discountPercentage, setDiscountPercentage] = useState(initial?.discountPercentage ?? 0);
  const [effectiveFrom, setEffectiveFrom] = useState(initial?.effectiveFrom ?? new Date().toISOString().slice(0, 10));
  const [effectiveTo, setEffectiveTo] = useState(initial?.effectiveTo ?? "");

  useEffect(() => {
    if (initial) {
      setPriceBookId(initial.priceBookId);
      setProductId(initial.productId);
      setCustomerId(initial.customerId != null ? String(initial.customerId) : "");
      setUnitPrice(initial.unitPrice);
      setDiscountPercentage(initial.discountPercentage);
      setEffectiveFrom(initial.effectiveFrom);
      setEffectiveTo(initial.effectiveTo ?? "");
    }
  }, [initial?.id]);

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    if (priceBookId <= 0 || productId <= 0 || !effectiveFrom) return;
    onSubmit({
      priceBookId,
      productId,
      customerId: customerId ? Number(customerId) : null,
      unitPrice,
      discountPercentage,
      effectiveFrom,
      effectiveTo: effectiveTo || null,
      changedBy: 1,
    });
  };

  return (
    <form onSubmit={submit} className="bg-white border rounded-lg p-6 space-y-5 max-w-3xl">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-xs text-slate-500 mb-1">Price Book *</label>
          <select value={priceBookId} onChange={(e) => setPriceBookId(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {books.map((b) => <option key={b.id} value={b.id}>{b.bookCode} â€” {b.bookName}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Product *</label>
          <select value={productId} onChange={(e) => setProductId(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {products.map((p) => <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Customer ID (optional)</label>
          <input value={customerId} onChange={(e) => setCustomerId(e.target.value)}
            placeholder="Leave blank for all customers"
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Unit Price *</label>
          <input type="number" step="0.01" min={0} value={unitPrice}
            onChange={(e) => setUnitPrice(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Discount %</label>
          <input type="number" step="0.01" min={0} max={100} value={discountPercentage}
            onChange={(e) => setDiscountPercentage(Number(e.target.value))}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Effective From *</label>
          <input type="date" value={effectiveFrom} onChange={(e) => setEffectiveFrom(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Effective To (optional)</label>
          <input type="date" value={effectiveTo} onChange={(e) => setEffectiveTo(e.target.value)}
            className="w-full border rounded px-3 py-1.5 text-sm" />
        </div>
      </div>

      <div className="flex justify-end gap-3 pt-3 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={submitting}
          className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Rule"}
        </button>
      </div>
    </form>
  );
}