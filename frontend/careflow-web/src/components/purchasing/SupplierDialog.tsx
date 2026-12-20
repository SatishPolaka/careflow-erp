import { useState } from "react";
import { useCreateSupplier } from "../../hooks/usePurchasingMutations";

export default function SupplierDialog({ open, onClose }: { open: boolean; onClose: () => void; }) {
  const [supplierName, setSupplierName] = useState("");
  const [contactPerson, setContactPerson] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [city, setCity] = useState("");
  const [country, setCountry] = useState("India");
  const mut = useCreateSupplier();

  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">New Supplier</h3>
        <input placeholder="Supplier Name *" value={supplierName} onChange={(e) => setSupplierName(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Contact Person" value={contactPerson} onChange={(e) => setContactPerson(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Phone" value={phone} onChange={(e) => setPhone(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="City" value={city} onChange={(e) => setCity(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Country" value={country} onChange={(e) => setCountry(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        {mut.isError && <div className="text-xs text-red-600">{(mut.error as any)?.response?.data?.message ?? "Failed"}</div>}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={!supplierName || mut.isPending}
            onClick={() => mut.mutate({ supplierName, contactPerson, email, phone, city, country }, { onSuccess: () => { onClose(); setSupplierName(""); setContactPerson(""); setEmail(""); setPhone(""); setCity(""); } })}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Save"}
          </button>
        </div>
      </div>
    </div>
  );
}