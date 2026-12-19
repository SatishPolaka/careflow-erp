import { useNavigate, useParams } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ProductForm from "../../components/products/ProductForm";
import Loader from "../../components/common/Loader";
import { useProduct } from "../../hooks/useProduct";
import { useUpdateProduct } from "../../hooks/useProductMutations";
import type { ProductFormValues } from "../../lib/validators/productSchemas";

export default function ProductEditPage() {
  const { id } = useParams();
  const productId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useProduct(productId);
  const mut = useUpdateProduct(productId);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Product not found.</div>;

  const onSubmit = (values: ProductFormValues) => {
    mut.mutate(values, { onSuccess: () => nav(`/products/${productId}`) });
  };

  return (
    <div>
      <PageHeader title={`Edit ${data.productName}`} subtitle={data.productCode} />
      <ProductForm initial={data} onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav(`/products/${productId}`)} />
    </div>
  );
}