import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import CustomerForm from "../../components/customers/CustomerForm";
import { useCreateCustomer } from "../../hooks/useCustomerMutations";
import type { CustomerFormValues } from "../../lib/validators/customerSchemas";

export default function CustomerCreatePage() {
  const nav = useNavigate();
  const mut = useCreateCustomer();

  const onSubmit = (values: CustomerFormValues) => {
    mut.mutate(values, {
      onSuccess: (created) => nav(`/customers/${created.id}`),
    });
  };

  return (
    <div>
      <PageHeader title="Create Customer" subtitle="Register a new customer in CareFlow ERP" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create customer"}
        </div>
      )}
      <CustomerForm onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav("/customers")} />
    </div>
  );
}