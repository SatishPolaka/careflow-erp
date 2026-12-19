import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import ContactList from "../../components/customers/ContactList";
import AddressList from "../../components/customers/AddressList";
import BranchList from "../../components/customers/BranchList";
import CustomerStatusDialog from "../../components/customers/CustomerStatusDialog";
import { useCustomer } from "../../hooks/useCustomer";

type Tab = "contacts" | "addresses" | "branches";

export default function CustomerDetailPage() {
  const { id } = useParams();
  const customerId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useCustomer(customerId);
  const [tab, setTab] = useState<Tab>("contacts");
  const [statusOpen, setStatusOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Customer not found.</div>;

  const tabBtn = (key: Tab, label: string) => (
    <button
      onClick={() => setTab(key)}
      className={`px-4 py-2 text-sm border-b-2 ${tab === key ? "border-blue-600 text-blue-600 font-medium" : "border-transparent text-slate-600"}`}
    >
      {label}
    </button>
  );

  return (
    <div>
      <PageHeader
        title={data.customerName}
        subtitle={`${data.customerNumber} · ${data.customerType.typeName}`}
        actions={
          <>
            <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            <button onClick={() => nav(`/customers/${customerId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            <Link to="/customers" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.accountStatus} /></div>
        <div><span className="text-slate-500">Currency: </span>{data.currency.currencyCode} ({data.currency.currencySymbol})</div>
        <div><span className="text-slate-500">Email: </span>{data.primaryEmail ?? "—"}</div>
        <div><span className="text-slate-500">Phone: </span>{data.primaryPhone ?? "—"}</div>
        <div><span className="text-slate-500">Website: </span>{data.website ?? "—"}</div>
        <div><span className="text-slate-500">Payment Terms: </span>{data.paymentTerms ?? "—"}</div>
        <div><span className="text-slate-500">Credit Limit: </span>{data.creditLimit.toLocaleString()}</div>
        <div><span className="text-slate-500">Created: </span>{new Date(data.createdAt).toLocaleString()}</div>
      </div>

      <div className="border-b mb-4 flex gap-2">
        {tabBtn("contacts", `Contacts (${data.contacts.length})`)}
        {tabBtn("addresses", `Addresses (${data.addresses.length})`)}
        {tabBtn("branches", `Branches (${data.branches.length})`)}
      </div>

      {tab === "contacts" && <ContactList customerId={customerId} />}
      {tab === "addresses" && <AddressList customerId={customerId} />}
      {tab === "branches" && <BranchList customerId={customerId} />}

      <CustomerStatusDialog
        customerId={customerId}
        currentStatus={data.accountStatus}
        open={statusOpen}
        onClose={() => setStatusOpen(false)}
      />
    </div>
  );
}