import { Link, Outlet, useLocation } from "react-router-dom";
import { useSystemSettings } from "../../hooks/useLookups";

export default function AppLayout() {
  const { data: settings } = useSystemSettings();
  const location = useLocation();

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
        {navItem("/customers", "Customers")}
        {navItem("/products", "Products")}
        {navItem("/orders", "Orders")}
        {navItem("/inventory", "Inventory")}
        {navItem("/purchasing", "Purchasing")}
        {navItem("/billing", "Billing")}
        {navItem("/pricing", "Pricing")}
      </aside>
      <div className="flex-1 flex flex-col">
        <header className="h-14 bg-white border-b flex items-center justify-end px-6 text-sm text-slate-600">
          Base currency: <span className="ml-1 font-semibold text-slate-900">{settings?.baseCurrency ?? "INR"}</span>
        </header>
        <main className="flex-1 p-6"><Outlet /></main>
      </div>
    </div>
  );
}