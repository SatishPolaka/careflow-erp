import { useState } from "react";
import { useCreatePriceBook } from "../../hooks/usePricingMutations";

export default function PriceBookDialog({ open, onClose }: { open: boolean; onClose: () => void; }) {
  const [bookName, setBookName] = useState("");
  const [description, setDescription] = useState("");
  const [isDefault, setIsDefault] = useState(false);
  const mut = useCreatePriceBook();

  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-3">
        <h3 className="font-semibold">New Price Book</h3>
        <input placeholder="Book Name *" value={bookName} onChange={(e) => setBookName(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <input placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)}
          className="w-full border rounded px-3 py-1.5 text-sm" />
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" checked={isDefault} onChange={(e) => setIsDefault(e.target.checked)} />
          Default book
        </label>
        {mut.isError && <div className="text-xs text-red-600">{(mut.error as any)?.response?.data?.message ?? "Failed"}</div>}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          <button disabled={!bookName || mut.isPending}
            onClick={() => mut.mutate({ bookName, description, isDefault }, { onSuccess: () => { onClose(); setBookName(""); setDescription(""); setIsDefault(false); } })}
            className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
            {mut.isPending ? "Saving..." : "Save"}
          </button>
        </div>
      </div>
    </div>
  );
}