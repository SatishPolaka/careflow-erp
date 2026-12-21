import { useState } from "react";
import PageHeader from "../../components/common/PageHeader";
import Loader from "../../components/common/Loader";
import StatusBadge from "../../components/common/StatusBadge";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { authApi } from "../../api/authApi";
import type { AuthUser } from "../../types/auth";

const ALL_ROLES = ["ADMIN","SALES_EXECUTIVE","WAREHOUSE_MANAGER","PURCHASING_MANAGER","FINANCE_EXECUTIVE","CUSTOMER_SERVICE_EXECUTIVE"];

export default function AdminUsersPage() {
  const qc = useQueryClient();
  const [search, setSearch] = useState("");
  const [showDialog, setShowDialog] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ["adminUsers", search],
    queryFn: () => authApi.listUsers({ search: search || undefined, page: 0, size: 50 }),
  });

  const createUser = useMutation({
    mutationFn: authApi.createUser,
    onSuccess: () => qc.invalidateQueries({ queryKey: ["adminUsers"] }),
  });

  const changeStatus = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) => authApi.changeUserStatus(id, status),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["adminUsers"] }),
  });

  const resetPassword = useMutation({
    mutationFn: ({ id, newPassword }: { id: number; newPassword: string }) =>
      authApi.resetPassword(id, newPassword, true),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["adminUsers"] }),
  });

  const users = data?.content ?? [];

  return (
    <div>
      <PageHeader
        title="User Management"
        subtitle="Admin-only: create users, assign roles, reset passwords"
        actions={<button onClick={() => setShowDialog(true)} className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New User</button>}
      />

      <div className="bg-white border rounded-lg p-4 mb-4 flex flex-wrap gap-3 items-end">
        <div className="flex-1 min-w-[220px]">
          <label className="block text-xs text-slate-500 mb-1">Search</label>
          <input className="w-full border rounded px-3 py-1.5 text-sm"
            placeholder="username, name, email..."
            value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <button onClick={() => setSearch("")} className="text-sm text-slate-600 underline">Reset</button>
      </div>

      {isLoading ? <Loader /> : (
        <div className="bg-white border rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="text-left px-4 py-2">Username</th>
                <th className="text-left px-4 py-2">Full Name</th>
                <th className="text-left px-4 py-2">Email</th>
                <th className="text-left px-4 py-2">Roles</th>
                <th className="text-left px-4 py-2">Status</th>
                <th className="text-left px-4 py-2">Must Change Pwd</th>
                <th className="text-right px-4 py-2">Actions</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u: AuthUser) => (
                <tr key={u.id} className="border-t">
                  <td className="px-4 py-2 font-mono">{u.username}</td>
                  <td className="px-4 py-2">{u.fullName}</td>
                  <td className="px-4 py-2">{u.email ?? "â€”"}</td>
                  <td className="px-4 py-2 text-xs">{u.roles.join(", ")}</td>
                  <td className="px-4 py-2"><StatusBadge status={u.status} /></td>
                  <td className="px-4 py-2">{u.mustChangePassword ? "Yes" : "No"}</td>
                  <td className="px-4 py-2 text-right space-x-2">
                    <button className="text-xs underline text-amber-700"
                      onClick={() => {
                        const newPwd = prompt("New password (min 8, letter+digit):");
                        if (newPwd) resetPassword.mutate({ id: u.id, newPassword: newPwd });
                      }}>Reset password</button>
                    <button className="text-xs underline"
                      onClick={() => changeStatus.mutate({ id: u.id, status: u.status === "ACTIVE" ? "INACTIVE" : "ACTIVE" })}>
                      {u.status === "ACTIVE" ? "Deactivate" : "Activate"}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showDialog && (
        <NewUserDialog
          onClose={() => setShowDialog(false)}
          onCreate={(payload) => createUser.mutate(payload, { onSuccess: () => setShowDialog(false) })}
          isPending={createUser.isPending}
          errorMessage={(createUser.error as any)?.response?.data?.message ?? null}
        />
      )}
    </div>
  );
}

function NewUserDialog({ onClose, onCreate, isPending, errorMessage }: {
  onClose: () => void;
  onCreate: (payload: any) => void;
  isPending: boolean;
  errorMessage: string | null;
}) {
  const [username, setUsername] = useState("");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [roles, setRoles] = useState<string[]>(["SALES_EXECUTIVE"]);

  const toggleRole = (r: string) => {
    setRoles((prev) => prev.includes(r) ? prev.filter((x) => x !== r) : [...prev, r]);
  };

  const submit = () => {
    if (!username || !fullName || !password || roles.length === 0) return;
    onCreate({ username, fullName, email: email || undefined, password, roles, mustChangePassword: true });
  };

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">New User</h3>
        <input placeholder="Username *" value={username} onChange={(e) => setUsername(e.target.value)} className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Full Name *" value={fullName} onChange={(e) => setFullName(e.target.value)} className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} className="w-full border rounded px-3 py-1.5 text-sm" />
        <input type="password" placeholder="Password * (min 8, letter+digit)" value={password} onChange={(e) => setPassword(e.target.value)} className="w-full border rounded px-3 py-1.5 text-sm" />
        <div>
          <label className="block text-xs text-slate-500 mb-1">Roles *</label>
          <div className="grid grid-cols-2 gap-1 text-sm">
            {ALL_ROLES.map((r) => (
              <label key={r} className="flex items-center gap-2">
                <input type="checkbox" checked={roles.includes(r)} onChange={() => toggleRole(r)} />
                <span className="text-xs">{r}</span>
              </label>
            ))}
          </div>
        </div>
        {errorMessage && <div className="text-xs text-red-600">{errorMessage}</div>}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button onClick={submit} disabled={isPending || !username || !fullName || !password || roles.length === 0}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {isPending ? "Creating..." : "Create"}
          </button>
        </div>
      </div>
    </div>
  );
}