import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { customersApi } from "../../api/customersApi";
import EmptyState from "../common/EmptyState";
import type { Branch } from "../../types/customer";

export default function BranchList({ customerId }: { customerId: number }) {
  const qc = useQueryClient();
  const { data = [], isLoading } = useQuery({
    queryKey: ["branches", customerId],
    queryFn: () => customersApi.listBranches(customerId),
  });
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ branchCode: "", branchName: "", branchManager: "", phone: "", email: "" });

  const addMut = useMutation({
    mutationFn: (payload: Partial<Branch>) => customersApi.addBranch(customerId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["branches", customerId] });
      qc.invalidateQueries({ queryKey: ["customer", customerId] });
      setOpen(false);
      setForm({ branchCode: "", branchName: "", branchManager: "", phone: "", email: "" });
    },
  });

  function renderDialog() {
    return (
      <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
        <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
          <h3 className="font-semibold">Add Branch</h3>
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Branch Code"
            value={form.branchCode} onChange={(e) => setForm({ ...form, branchCode: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Branch Name"
            value={form.branchName} onChange={(e) => setForm({ ...form, branchName: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Branch Manager"
            value={form.branchManager} onChange={(e) => setForm({ ...form, branchManager: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Phone"
            value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <input className="w-full border rounded px-3 py-1.5 text-sm" placeholder="Email"
            value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <div className="flex justify-end gap-2 pt-2">
            <button onClick={() => setOpen(false)} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
            <button onClick={() => addMut.mutate(form)} disabled={addMut.isPending || !form.branchCode || !form.branchName}
              className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">Save</button>
          </div>
        </div>
      </div>
    );
  }

  if (isLoading) return <div className="py-6 text-sm text-slate-500">Loading branches…</div>;

  return (
    <div>
      <div className="flex justify-end mb-3">
        <button onClick={() => setOpen(true)} className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded">+ Add Branch</button>
      </div>
      {data.length === 0 ? (
        <EmptyState title="No branches yet" subtitle="Add branches for this customer." />
      ) : (
        <table className="w-full text-sm bg-white border rounded">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="text-left px-3 py-2">Code</th>
              <th className="text-left px-3 py-2">Name</th>
              <th className="text-left px-3 py-2">Manager</th>
              <th className="text-left px-3 py-2">Phone</th>
              <th className="text-left px-3 py-2">Email</th>
            </tr>
          </thead>
          <tbody>
            {data.map((b) => (
              <tr key={b.id} className="border-t">
                <td className="px-3 py-2 font-mono">{b.branchCode}</td>
                <td className="px-3 py-2">{b.branchName}</td>
                <td className="px-3 py-2">{b.branchManager ?? "—"}</td>
                <td className="px-3 py-2">{b.phone ?? "—"}</td>
                <td className="px-3 py-2">{b.email ?? "—"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {open && renderDialog()}
    </div>
  );
}
