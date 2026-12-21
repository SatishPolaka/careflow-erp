import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useSystemSettings } from "../../hooks/useLookups";
import { useAuth } from "../../hooks/useAuth";
import { useState } from "react";

const NAV: { to: string; label: string; roles: string[] }[] = [
  { to: "/customers", label: "Customers", roles: ["ADMIN","SALES_EXECUTIVE","CUSTOMER_SERVICE_EXECUTIVE"] },
  { to: "/products",  label: "Products",  roles: ["ADMIN","SALES_EXECUTIVE","PURCHASING_MANAGER","WAREHOUSE_MANAGER"] },
  { to: "/orders",    label: "Orders",    roles: ["ADMIN","SALES_EXECUTIVE","CUSTOMER_SERVICE_EXECUTIVE"] },
  { to: "/inventory", label: "Inventory", roles: ["ADMIN","WAREHOUSE_MANAGER","PURCHASING_MANAGER"] },
  { to: "/purchasing",label: "Purchasing",roles: ["ADMIN","PURCHASING_MANAGER"] },
  { to: "/billing",   label: "Billing",   roles: ["ADMIN","FINANCE_EXECUTIVE","SALES_EXECUTIVE"] },
  { to: "/pricing",   label: "Pricing",   roles: ["ADMIN","FINANCE_EXECUTIVE","SALES_EXECUTIVE"] },
  { to: "/contracts", label: "Contracts", roles: ["ADMIN","SALES_EXECUTIVE","PURCHASING_MANAGER"] },
  { to: "/admin/users", label: "Users",  roles: ["ADMIN"] },
];

export default function AppLayout() {
  const { data: settings } = useSystemSettings();
  const { user, logout, hasAnyRole, isAdmin } = useAuth();
  const location = useLocation();
  const nav = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);

  const navItem = (to: string, label: string) => {
    const active = location.pathname.startsWith(to);
    return (
      <Link to={to}
        className={`block px-4 py-2 rounded-md text-sm font-medium ${
          active ? "bg-slate-800 text-white" : "text-slate-300 hover:bg-slate-800/60"
        }`}>
        {label}
      </Link>
    );
  };

  return (
    <div className="min-h-screen flex">
      <aside className="w-60 bg-slate-900 text-white p-4 space-y-2">
        <div className="text-lg font-semibold mb-6 px-2">{settings?.organisationName ?? "CareFlow ERP"}</div>
        {NAV.filter((n) => hasAnyRole(n.roles)).map((n) => (
          <div key={n.to}>{navItem(n.to, n.label)}</div>
        ))}
        {isAdmin && <div className="pt-4 border-t border-slate-700 mt-4 text-xs text-slate-500">Admin Section</div>}
        <div className="pt-4">
          <Link to="/change-password" className="block px-4 py-2 text-xs text-slate-400 hover:text-white">
            Change password
          </Link>
        </div>
      </aside>
      <div className="flex-1 flex flex-col">
        <header className="h-14 bg-white border-b flex items-center justify-between px-6 text-sm text-slate-600">
          <div>Base currency: <span className="ml-1 font-semibold text-slate-900">{settings?.baseCurrency ?? "INR"}</span></div>
          <div className="relative">
            <button onClick={() => setMenuOpen((v) => !v)} className="flex items-center gap-2 text-sm">
              <span className="font-medium text-slate-800">{user?.username}</span>
              <span className="text-xs text-slate-400">({user?.roles?.join(", ")})</span>
              <span>▾</span>
            </button>
            {menuOpen && (
              <div className="absolute right-0 mt-2 w-48 bg-white border rounded shadow-lg z-50">
                <div className="px-4 py-2 text-xs text-slate-500 border-b">
                  {user?.fullName}<br/>
                  <span className="text-xs">{user?.email}</span>
                </div>
                <button onClick={() => { setMenuOpen(false); nav("/change-password"); }}
                  className="w-full text-left px-4 py-2 text-sm hover:bg-slate-50">Change password</button>
                <button onClick={() => { setMenuOpen(false); logout(); nav("/login"); }}
                  className="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-slate-50">Logout</button>
              </div>
            )}
          </div>
        </header>
        <main className="flex-1 p-6"><Outlet /></main>
      </div>
    </div>
  );
}