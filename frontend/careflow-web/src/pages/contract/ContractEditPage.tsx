import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ContractForm from "./ContractForm";
import Loader from "../../components/common/Loader";
import { useContract } from "../../hooks/useContracts";
import { useUpdateContract } from "../../hooks/useContractMutations";

export default function ContractEditPage() {
  const { id } = useParams();
  const contractId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useContract(contractId);
  const mut = useUpdateContract(contractId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Contract not found.</div>;
  if (data.status !== "DRAFT") return (
    <div>
      <PageHeader title={`Edit ${data.contractNumber}`} />
      <div className="p-4 bg-amber-50 border border-amber-200 text-amber-800 rounded">
        Only DRAFT contracts can be edited. This contract is {data.status}.
      </div>
    </div>
  );

  return (
    <div>
      <PageHeader title={`Edit ${data.contractNumber}`} subtitle={data.contractName} />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Update failed"}
        </div>
      )}
      <ContractForm
        initial={data}
        onSubmit={(v) => mut.mutate(v, { onSuccess: () => nav(`/contracts/${contractId}`) })}
        submitting={mut.isPending}
        onCancel={() => nav(`/contracts/${contractId}`)}
      />
    </div>
  );
}