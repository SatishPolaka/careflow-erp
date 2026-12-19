import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import CustomerForm from "../../components/customers/CustomerForm";
import Loader from "../../components/common/Loader";
import { useCustomer } from "../../hooks/useCustomer";
import { useUpdateCustomer } from "../../hooks/useCustomerMutations";
import type { CustomerFormValues } from "../../lib/validators/customerSchemas";

export default function CustomerEditPage() {
  const { id } = useParams();
  const customerId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useCustomer(customerId);
  const mut = useUpdateCustomer(customerId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Customer not found.</div>;

  const onSubmit = (values: CustomerFormValues) => {
    mut.mutate(values, { onSuccess: () => nav(`/customers/${customerId}`) });
  };

  return (
    <div>
      <PageHeader title={`Edit ${data.customerName}`} subtitle={data.customerNumber} />
      <CustomerForm initial={data} onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav(`/customers/${customerId}`)} />
    </div>
  );
}