import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import OrderForm from "../../components/orders/OrderForm";
import { useCreateOrder } from "../../hooks/useOrderMutations";
import type { CreateOrderRequest } from "../../types/order";

export default function OrderCreatePage() {
  const nav = useNavigate();
  const mut = useCreateOrder();

  const onSubmit = (values: CreateOrderRequest) => {
    mut.mutate(values, {
      onSuccess: (created) => nav(`/orders/${created.id}`),
    });
  };

  return (
    <div>
      <PageHeader title="Create Order" subtitle="New customer order (DRAFT)" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create order"}
        </div>
      )}
      <OrderForm onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav("/orders")} />
    </div>
  );
}