import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { customersApi } from "../../api/customersApi";
import EmptyState from "../common/EmptyState";
import type { Contact } from "../../types/customer";

export default function ContactList({ customerId }: { customerId: number }) {
  const qc = useQueryClient();
  const { data = [], isLoading } = useQuery({
    queryKey: ["contacts", customerId],
    queryFn: () => customersApi.listContacts(customerId),
  });
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ contactName: "", contactType: "PURCHASE", email: "", phone: "", isPrimary: false });

  const addMut = useMutation({
    mutationFn: (payload: Partial<Contact>) => customersApi.addContact(customerId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["contacts", customerId] });
      qc.invalidateQueries({ queryKey: ["customer", customerId] });
      setOpen(false);
      setForm({ contactName: "", contactType: "PURCHASE", email: "", phone: "", isPrimary: false });
    },
  });

  if (isLoading) return <div className="py-6 text-sm text-slate-500">Loading contacts…</div>;
  if (!data.length && !open) return (
    <div>
      <div className="flex justify-end mb-3">
        <button onClick={() => setOpen(true)} className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded">+ Add Contact</button>
      </div>
      <EmptyState title="No contacts yet" subtitle="Add a contact to get started." />
      {open && renderDialog()}
    </div>
  );

  function renderDialog() {
    return (
      <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
        <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
          <h3 className="font-semibold">Add Contact</h3>
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Contact Name"
            value={form.contactName} onChange={(e) => setForm({ ...form, contactName: e.target.value })} />
          <select className="w-full border rounded px-3 py-1.5 text-sm"
            value={form.contactType} onChange={(e) => setForm({ ...form, contactType: e.target.value })}>
            <option>PURCHASE</option><option>FINANCE</option><option>OPERATIONS</option><option>PRIMARY</option><option>OTHER</option>
          </select>
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Email"
            value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Phone"
            value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={form.isPrimary} onChange={(e) => setForm({ ...form, isPrimary: e.target.checked })} />
            Primary contact
          </label>
          <div className="flex justify-end gap-2 pt-2">
            <button onClick={() => setOpen(false)} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
            <button onClick={() => addMut.mutate(form)} disabled={addMut.isPending || !form.contactName}
              className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">Save</button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="flex justify-end mb-3">
        <button onClick={() => setOpen(true)} className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded">+ Add Contact</button>
      </div>
      <table className="w-full text-sm bg-white border rounded">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="text-left px-3 py-2">Name</th>
            <th className="text-left px-3 py-2">Type</th>
            <th className="text-left px-3 py-2">Email</th>
            <th className="text-left px-3 py-2">Phone</th>
            <th className="text-left px-3 py-2">Primary</th>
          </tr>
        </thead>
        <tbody>
          {data.map((c) => (
            <tr key={c.id} className="border-t">
              <td className="px-3 py-2">{c.contactName}</td>
              <td className="px-3 py-2">{c.contactType}</td>
              <td className="px-3 py-2">{c.email ?? "—"}</td>
              <td className="px-3 py-2">{c.phone ?? "—"}</td>
              <td className="px-3 py-2">{c.isPrimary ? "✓" : ""}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {open && renderDialog()}
    </div>
  );
}