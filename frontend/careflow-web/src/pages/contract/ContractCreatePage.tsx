import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ContractForm from "./ContractForm";
import { useCreateContract } from "../../hooks/useContractMutations";

export default function ContractCreatePage() {
  const nav = useNavigate();
  const mut = useCreateContract();

  return (
    <div>
      <PageHeader title="Create Contract" subtitle="New customer contract (DRAFT)" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create contract"}
        </div>
      )}
      <ContractForm
        onSubmit={(v) => mut.mutate(v, { onSuccess: (c) => nav(`/contracts/${c.id}`) })}
        submitting={mut.isPending}
        onCancel={() => nav("/contracts")}
      />
    </div>
  );
}