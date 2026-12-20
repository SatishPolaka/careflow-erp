import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import PriceRuleForm from "./PriceRuleForm";
import Loader from "../../components/common/Loader";
import { usePriceRule } from "../../hooks/usePricing";
import { useUpdatePriceRule } from "../../hooks/usePricingMutations";

export default function PriceRuleEditPage() {
  const { id } = useParams();
  const ruleId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = usePriceRule(ruleId);
  const mut = useUpdatePriceRule(ruleId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Rule not found.</div>;

  return (
    <div>
      <PageHeader title={`Edit ${data.ruleCode}`} subtitle={`${data.productCode} â€” ${data.productName}`} />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Update failed"}
        </div>
      )}
      <PriceRuleForm
        initial={data}
        onSubmit={(v) => mut.mutate(v, { onSuccess: () => nav(`/pricing/${ruleId}`) })}
        submitting={mut.isPending}
        onCancel={() => nav(`/pricing/${ruleId}`)}
      />
    </div>
  );
}