import { useState } from "react";
import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import { useCreateInvoice, useCreateFromOrder } from "../../hooks/useBillingMutations";
import { useCustomers } from "../../hooks/useCustomers";
import { useProducts } from "../../hooks/useProducts";
import { useOrders } from "../../hooks/useOrders";
import type { InvoiceItemInput } from "../../types/billing";

type Mode = "from-order" | "manual";

interface LineRow { productId: number; quantity: number; unitPrice: number; taxPercentage: number; discountPercentage: number; }

export default function InvoiceCreatePage() {
  const nav = useNavigate();
  const [mode, setMode] = useState<Mode>("from-order");

  // From-order
  const { data: ordersData } = useOrders({ page: 0, size: 50, status: "CONFIRMED" });
  const { data: processingOrders } = useOrders({ page: 0, size: 50, status: "PROCESSING" });
  const { data: shippedOrders } = useOrders({ page: 0, size: 50, status: "SHIPPED" });
  const { data: deliveredOrders } = useOrders({ page: 0, size: 50, status: "DELIVERED" });

  const candidateOrders = [
    ...(ordersData?.content ?? []),
    ...(processingOrders?.content ?? []),
    ...(shippedOrders?.content ?? []),
    ...(deliveredOrders?.content ?? []),
  ];

  const [orderId, setOrderId] = useState(0);
  const [invoiceDate, setInvoiceDate] = useState(new Date().toISOString().slice(0, 10));
  const [dueDate, setDueDate] = useState("");
  const [notes, setNotes] = useState("");
  const createFromOrderMut = useCreateFromOrder();

  // Manual
  const { data: custData } = useCustomers({ page: 0, size: 100, status: "ACTIVE" });
  const customers = custData?.content ?? [];
  const { data: prodData } = useProducts({ page: 0, size: 100, status: "ACTIVE" });
  const products = prodData?.content ?? [];

  const [customerId, setCustomerId] = useState(0);
  const [lines, setLines] = useState<LineRow[]>([{ productId: 0, quantity: 1, unitPrice: 0, taxPercentage: 0, discountPercentage: 0 }]);
  const createManualMut = useCreateInvoice();

  const addLine = () => setLines((l) => [...l, { productId: 0, quantity: 1, unitPrice: 0, taxPercentage: 0, discountPercentage: 0 }]);
  const removeLine = (idx: number) => setLines((l) => l.filter((_, i) => i !== idx));
  const updateLine = (idx: number, patch: Partial<LineRow>) =>
    setLines((l) => l.map((row, i) => (i === idx ? { ...row, ...patch } : row)));

  const submitFromOrder = (e: React.FormEvent) => {
    e.preventDefault();
    if (orderId <= 0) return;
    createFromOrderMut.mutate(
      { orderId, payload: { invoiceDate, dueDate: dueDate || undefined, notes: notes || undefined, createdBy: 1 } },
      { onSuccess: (created) => nav(`/billing/${created.id}`) }
    );
  };

  const submitManual = (e: React.FormEvent) => {
    e.preventDefault();
    if (customerId <= 0 || !lines.length) return;
    const customer = customers.find((c) => c.id === customerId);
    if (!customer) return;
    const items: InvoiceItemInput[] = lines
      .filter((l) => l.productId > 0 && l.quantity > 0)
      .map((l) => {
        const p = products.find((pr) => pr.id === l.productId);
        return {
          productId: l.productId,
          productCode: p?.productCode ?? "UNKNOWN",
          productName: p?.productName ?? "UNKNOWN",
          quantity: l.quantity,
          unitPrice: l.unitPrice,
          taxPercentage: l.taxPercentage,
          discountPercentage: l.discountPercentage,
        };
      });
    if (!items.length) return;
    createManualMut.mutate(
      {
        customerId,
        customerName: customer.customerName,
        invoiceDate,
        dueDate: dueDate || undefined,
        notes: notes || undefined,
        createdBy: 1,
        items,
      },
      { onSuccess: (created) => nav(`/billing/${created.id}`) }
    );
  };

  return (
    <div>
      <PageHeader title="Create Invoice" subtitle="Create from an existing order or manually" />

      <div className="flex gap-2 mb-4">
        <button onClick={() => setMode("from-order")}
          className={`px-4 py-2 text-sm rounded ${mode === "from-order" ? "bg-blue-600 text-white" : "bg-white border"}`}>
          From Order
        </button>
        <button onClick={() => setMode("manual")}
          className={`px-4 py-2 text-sm rounded ${mode === "manual" ? "bg-blue-600 text-white" : "bg-white border"}`}>
          Manual
        </button>
      </div>

      {mode === "from-order" && (
        <form onSubmit={submitFromOrder} className="bg-white border rounded-lg p-6 space-y-4 max-w-3xl">
          <div>
            <label className="block text-xs text-slate-500 mb-1">Order * (confirmed or later)</label>
            <select value={orderId} onChange={(e) => setOrderId(Number(e.target.value))}
              className="w-full border rounded px-3 py-1.5 text-sm">
              <option value={0}>Select order...</option>
              {candidateOrders.map((o) => (
                <option key={o.id} value={o.id}>{o.orderNumber} â€” {o.customerName} [{o.status}]</option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs text-slate-500 mb-1">Invoice Date *</label>
              <input type="date" value={invoiceDate} onChange={(e) => setInvoiceDate(e.target.value)}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Due Date</label>
              <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
          </div>
          <div>
            <label className="block text-xs text-slate-500 mb-1">Notes</label>
            <input value={notes} onChange={(e) => setNotes(e.target.value)}
              className="w-full border rounded px-3 py-1.5 text-sm" />
          </div>
          {createFromOrderMut.isError && (
            <div className="text-xs text-red-600">
              {(createFromOrderMut.error as any)?.response?.data?.message ?? "Failed to create invoice"}
            </div>
          )}
          <div className="flex justify-end gap-3 pt-2 border-t">
            <button type="button" onClick={() => nav("/billing")} className="px-4 py-2 text-sm border rounded">Cancel</button>
            <button type="submit" disabled={orderId <= 0 || createFromOrderMut.isPending}
              className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
              {createFromOrderMut.isPending ? "Saving..." : "Create Invoice"}
            </button>
          </div>
        </form>
      )}

      {mode === "manual" && (
        <form onSubmit={submitManual} className="bg-white border rounded-lg p-6 space-y-4 max-w-4xl">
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
              <label className="block text-xs text-slate-500 mb-1">Invoice Date *</label>
              <input type="date" value={invoiceDate} onChange={(e) => setInvoiceDate(e.target.value)}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Due Date</label>
              <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Notes</label>
              <input value={notes} onChange={(e) => setNotes(e.target.value)}
                className="w-full border rounded px-3 py-1.5 text-sm" />
            </div>
          </div>

          <h2 className="text-lg font-semibold pt-2 border-t">Items</h2>
          <div className="space-y-2">
            {lines.map((line, idx) => (
              <div key={idx} className="grid grid-cols-12 gap-2 items-end">
                <div className="col-span-5">
                  <label className="block text-xs text-slate-500 mb-1">Product</label>
                  <select value={line.productId}
                    onChange={(e) => {
                      const pid = Number(e.target.value);
                      const p = products.find((x) => x.id === pid);
                      updateLine(idx, {
                        productId: pid,
                        unitPrice: p?.listPrice ?? 0,
                      });
                    }}
                    className="w-full border rounded px-3 py-1.5 text-sm">
                    <option value={0}>Select product...</option>
                    {products.map((p) => <option key={p.id} value={p.id}>{p.productCode} â€” {p.productName}</option>)}
                  </select>
                </div>
                <div className="col-span-1">
                  <label className="block text-xs text-slate-500 mb-1">Qty</label>
                  <input type="number" min={1} value={line.quantity}
                    onChange={(e) => updateLine(idx, { quantity: Number(e.target.value) })}
                    className="w-full border rounded px-2 py-1.5 text-sm" />
                </div>
                <div className="col-span-2">
                  <label className="block text-xs text-slate-500 mb-1">Unit Price</label>
                  <input type="number" step="0.01" min={0} value={line.unitPrice}
                    onChange={(e) => updateLine(idx, { unitPrice: Number(e.target.value) })}
                    className="w-full border rounded px-2 py-1.5 text-sm" />
                </div>
                <div className="col-span-1">
                  <label className="block text-xs text-slate-500 mb-1">Tax %</label>
                  <input type="number" step="0.01" value={line.taxPercentage}
                    onChange={(e) => updateLine(idx, { taxPercentage: Number(e.target.value) })}
                    className="w-full border rounded px-2 py-1.5 text-sm" />
                </div>
                <div className="col-span-1">
                  <label className="block text-xs text-slate-500 mb-1">Disc %</label>
                  <input type="number" step="0.01" value={line.discountPercentage}
                    onChange={(e) => updateLine(idx, { discountPercentage: Number(e.target.value) })}
                    className="w-full border rounded px-2 py-1.5 text-sm" />
                </div>
                <div className="col-span-2 pb-1">
                  <button type="button" onClick={() => removeLine(idx)} disabled={lines.length === 1}
                    className="w-full px-2 py-1.5 text-xs border rounded text-red-600 disabled:opacity-40">Remove</button>
                </div>
              </div>
            ))}
            <button type="button" onClick={addLine} className="px-3 py-1.5 text-sm border rounded">+ Add Line</button>
          </div>

          {createManualMut.isError && (
            <div className="text-xs text-red-600">
              {(createManualMut.error as any)?.response?.data?.message ?? "Failed to create invoice"}
            </div>
          )}
          <div className="flex justify-end gap-3 pt-2 border-t">
            <button type="button" onClick={() => nav("/billing")} className="px-4 py-2 text-sm border rounded">Cancel</button>
            <button type="submit" disabled={customerId <= 0 || createManualMut.isPending}
              className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
              {createManualMut.isPending ? "Saving..." : "Create Invoice"}
            </button>
          </div>
        </form>
      )}
    </div>
  );
}