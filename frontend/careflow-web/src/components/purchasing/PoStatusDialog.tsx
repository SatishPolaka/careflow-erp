import { useState } from "react";
import { useChangePoStatus } from "../../hooks/usePurchasingMutations";

const NEXT: Record<string, string[]> = {
  DRAFT: ["APPROVED", "CANCELLED"],
  APPROVED: ["ORDERED", "CANCELLED"],
  ORDERED: ["CANCELLED"],
  PARTIALLY_RECEIVED: [],
  RECEIVED: [],
  CANCELLED: [],
};

export default function PoStatusDialog({ poId, currentStatus, open, onClose }: {
  poId: number; currentStatus: string; open: boolean; onClose: () => void;
}) {
  const options = NEXT[currentStatus] ?? [];
  const [status, setStatus] = useState(options[0] ?? "");
  const [remarks, setRemarks] = useState("");
  const mut = useChangePoStatus(poId);

  if (!open) return null;

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg p-6 w-full max-w-sm space-y-3">
        <h3 className="font-semibold">Change PO Status</h3>
        <div className="text-xs text-slate-500">Current: {currentStatus}</div>
        {options.length === 0 ? (
          <div className="text-sm text-slate-600">No further manual transitions available.</div>
        ) : (
          <>
            <select className="w-full border rounded px-3 py-1.5 text-sm" value={status} onChange={(e) => setStatus(e.target.value)}>
              {options.map((o) => <option key={o} value={o}>{o}</option>)}
            </select>
            <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)}
              className="w-full border rounded px-3 py-1.5 text-sm" />
          </>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <button onClick={onClose} className="px-3 py-1.5 text-sm border rounded">Cancel</button>
          {options.length > 0 && (
            <button
              onClick={() => mut.mutate({ status, remarks, changedBy: 1 }, { onSuccess: onClose })}
              disabled={mut.isPending}
              className="px-3 py-1.5 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
              {mut.isPending ? "Updating..." : "Update"}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}