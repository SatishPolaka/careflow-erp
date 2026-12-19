import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import OrderForm from "../../components/orders/OrderForm";
import Loader from "../../components/common/Loader";
import { useOrder } from "../../hooks/useOrder";
import { useUpdateOrder } from "../../hooks/useOrderMutations";
import type { CreateOrderRequest } from "../../types/order";

export default function OrderEditPage() {
  const { id } = useParams();
  const orderId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useOrder(orderId);
  const mut = useUpdateOrder(orderId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Order not found.</div>;
  if (data.status !== "DRAFT") return (
    <div>
      <PageHeader title={`Edit ${data.orderNumber}`} />
      <div className="p-4 bg-amber-50 border border-amber-200 text-amber-800 rounded">
        Only DRAFT orders can be edited. This order is in status {data.status}.
      </div>
    </div>
  );

  const onSubmit = (values: CreateOrderRequest) => {
    mut.mutate(values, { onSuccess: () => nav(`/orders/${orderId}`) });
  };

  return (
    <div>
      <PageHeader title={`Edit ${data.orderNumber}`} subtitle={data.customerName} />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to update order"}
        </div>
      )}
      <OrderForm initial={data} onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav(`/orders/${orderId}`)} />
    </div>
  );
}