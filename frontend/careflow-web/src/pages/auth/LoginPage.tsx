import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../../api/authApi";
import { useAuthStore } from "../../store/authStore";

export default function LoginPage() {
  const nav = useNavigate();
  const login = useAuthStore((s) => s.login);

  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const resp = await authApi.login(username, password);
      login(resp.accessToken, resp.user);
      if (resp.user.mustChangePassword) {
        nav("/change-password", { replace: true });
      } else {
        nav("/customers", { replace: true });
      }
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Invalid username or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100">
      <form onSubmit={submit} className="bg-white rounded-lg border p-8 w-full max-w-sm space-y-4">
        <div>
          <h1 className="text-xl font-bold text-slate-900">CareFlow ERP</h1>
          <p className="text-sm text-slate-500">Sign in to continue</p>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Username</label>
          <input value={username} onChange={(e) => setUsername(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm" autoFocus />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Password</label>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
            className="w-full border rounded px-3 py-2 text-sm" />
        </div>
        {error && <div className="text-xs text-red-600">{error}</div>}
        <button type="submit" disabled={loading || !username || !password}
          className="w-full bg-blue-600 text-white rounded px-3 py-2 text-sm disabled:opacity-50">
          {loading ? "Signing in..." : "Sign in"}
        </button>
      </form>
    </div>
  );
}