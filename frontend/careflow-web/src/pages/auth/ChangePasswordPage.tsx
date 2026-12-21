import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../../api/authApi";
import { useAuthStore } from "../../store/authStore";

export default function ChangePasswordPage() {
  const nav = useNavigate();
  const user = useAuthStore((s) => s.user);
  const updateUser = useAuthStore((s) => s.updateUser);

  const [current, setCurrent] = useState("");
  const [newPass, setNewPass] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const forced = user?.mustChangePassword === true;

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    if (newPass !== confirm) { setError("Passwords do not match"); return; }
    setLoading(true);
    try {
      await authApi.changePassword(current, newPass);
      if (user) updateUser({ ...user, mustChangePassword: false });
      nav("/customers", { replace: true });
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Failed to change password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100">
      <form onSubmit={submit} className="bg-white rounded-lg border p-8 w-full max-w-sm space-y-4">
        <div>
          <h1 className="text-xl font-bold">Change Password</h1>
          {forced && (
            <p className="text-xs text-amber-700 mt-1">
              You must change your password before continuing.
            </p>
          )}
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Current password</label>
          <input type="password" value={current} onChange={(e) => setCurrent(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm" autoFocus />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">New password (min 8, letter+digit)</label>
          <input type="password" value={newPass} onChange={(e) => setNewPass(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm" />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Confirm new password</label>
          <input type="password" value={confirm} onChange={(e) => setConfirm(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm" />
        </div>
        {error && <div className="text-xs text-red-600">{error}</div>}
        <button type="submit" disabled={loading || !current || !newPass || !confirm}
          className="w-full bg-blue-600 text-white rounded px-3 py-2 text-sm disabled:opacity-50">
          {loading ? "Saving..." : "Change password"}
        </button>
      </form>
    </div>
  );
}