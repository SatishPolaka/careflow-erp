import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import PriceRuleForm from "./PriceRuleForm";
import { useCreatePriceRule } from "../../hooks/usePricingMutations";

export default function PriceRuleCreatePage() {
  const nav = useNavigate();
  const mut = useCreatePriceRule();

  return (
    <div>
      <PageHeader title="Create Price Rule" subtitle="Assign a price for a product on a price book" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create rule"}
        </div>
      )}
      <PriceRuleForm
        onSubmit={(v) => mut.mutate(v, { onSuccess: (r) => nav(`/pricing/${r.id}`) })}
        submitting={mut.isPending}
        onCancel={() => nav("/pricing")}
      />
    </div>
  );
}