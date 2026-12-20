import { useState } from "react";
import { pricingApi } from "../../api/pricingApi";
import { useProducts } from "../../hooks/useProducts";
import type { ResolvedPrice } from "../../types/pricing";

export default function ResolvePriceWidget() {
  const { data: prodData } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = prodData?.content ?? [];

  const [productId, setProductId] = useState(0);
  const [customerId, setCustomerId] = useState("");
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [result, setResult] = useState<ResolvedPrice | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const run = async () => {
    setLoading(true); setError(null); setResult(null);
    try {
      const r = await pricingApi.resolve({
        productId,
        customerId: customerId ? Number(customerId) : undefined,
        date: date || undefined,
      });
      setResult(r);
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Resolve failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white border rounded-lg p-4">
      <div className="text-sm font-medium mb-3">Resolve Price</div>
      <div className="flex flex-wrap gap-3 items-end">
        <div>
          <label className="block text-xs text-slate-500 mb-1">Product</label>
          <select value={productId} onChange={(e) => setProductId(Number(e.target.value))}
            className="border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {products.map((p) => <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Customer ID (optional)</label>
          <input className="border rounded px-3 py-1.5 text-sm w-32" value={customerId}
            onChange={(e) => setCustomerId(e.target.value)} placeholder="1" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Date</label>
          <input type="date" className="border rounded px-3 py-1.5 text-sm" value={date}
            onChange={(e) => setDate(e.target.value)} />
        </div>
        <button disabled={productId <= 0 || loading} onClick={run}
          className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {loading ? "Resolving..." : "Resolve"}
        </button>
      </div>
      {error && <div className="mt-3 text-sm text-red-600">{error}</div>}
      {result && (
        <div className="mt-3 grid grid-cols-4 gap-3 text-sm border-t pt-3">
          <div><span className="text-slate-500">Rule: </span>{result.ruleCode}</div>
          <div><span className="text-slate-500">Book: </span>{result.priceBookCode}</div>
          <div><span className="text-slate-500">Unit Price: </span>{result.unitPrice.toLocaleString()}</div>
          <div><span className="text-slate-500">Discount: </span>{result.discountPercentage}%</div>
          <div className="col-span-4"><span className="text-slate-500">Net Price: </span>
            <span className="font-semibold text-emerald-700">{result.netPrice.toLocaleString()}</span></div>
        </div>
      )}
    </div>
  );
}