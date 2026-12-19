import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { customersApi } from "../../api/customersApi";
import EmptyState from "../common/EmptyState";
import type { Address } from "../../types/customer";

export default function AddressList({ customerId }: { customerId: number }) {
  const qc = useQueryClient();
  const { data = [], isLoading } = useQuery({
    queryKey: ["addresses", customerId],
    queryFn: () => customersApi.listAddresses(customerId),
  });
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({
    addressType: "BILLING", addressLine1: "", city: "", state: "",
    country: "India", postalCode: "", isDefault: false,
  });

  const addMut = useMutation({
    mutationFn: (payload: Partial<Address>) => customersApi.addAddress(customerId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["addresses", customerId] });
      qc.invalidateQueries({ queryKey: ["customer", customerId] });
      setOpen(false);
      setForm({ addressType: "BILLING", addressLine1: "", city: "", state: "", country: "India", postalCode: "", isDefault: false });
    },
  });

  function renderDialog() {
    return (
      <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
        <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
          <h3 className="font-semibold">Add Address</h3>
          <select className="w-full border rounded px-3 py-1.5 text-sm"
            value={form.addressType} onChange={(e) => setForm({ ...form, addressType: e.target.value })}>
            <option>BILLING</option><option>SHIPPING</option><option>BOTH</option>
          </select>
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Address Line 1"
            value={form.addressLine1} onChange={(e) => setForm({ ...form, addressLine1: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="City"
            value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="State"
            value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Country"
            value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Postal Code"
            value={form.postalCode} onChange={(e) => setForm({ ...form, postalCode: e.target.value })} />
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={form.isDefault} onChange={(e) => setForm({ ...form, isDefault: e.target.checked })} />
            Default address
          </label>
          <div className="flex justify-end gap-2 pt-2">
            <button onClick={() => setOpen(false)} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
            <button onClick={() => addMut.mutate(form)}
              disabled={addMut.isPending || !form.addressLine1 || !form.city || !form.state || !form.postalCode}
              className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">Save</button>
          </div>
        </div>
      </div>
    );
  }

  if (isLoading) return <div className="py-6 text-sm text-slate-500">Loading addresses…</div>;

  return (
    <div>
      <div className="flex justify-end mb-3">
        <button onClick={() => setOpen(true)} className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded">+ Add Address</button>
      </div>
      {data.length === 0 ? (
        <EmptyState title="No addresses yet" subtitle="Add billing or shipping addresses." />
      ) : (
        <table className="w-full text-sm bg-white border rounded">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-3 py-2">Type</th>
              <th className="text-left px-3 py-2">Line 1</th>
              <th className="text-left px-3 py-2">City</th>
              <th className="text-left px-3 py-2">State</th>
              <th className="text-left px-3 py-2">Postal</th>
              <th className="text-left px-3 py-2">Default</th>
            </tr>
          </thead>
          <tbody>
            {data.map((a) => (
              <tr key={a.id} className="border-t">
                <td className="px-3 py-2">{a.addressType}</td>
                <td className="px-3 py-2">{a.addressLine1}</td>
                <td className="px-3 py-2">{a.city}</td>
                <td className="px-3 py-2">{a.state}</td>
                <td className="px-3 py-2">{a.postalCode}</td>
                <td className="px-3 py-2">{a.isDefault ? "✓" : ""}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {open && renderDialog()}
    </div>
  );
}