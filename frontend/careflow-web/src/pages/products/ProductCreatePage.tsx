import { useNavigate } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import ProductForm from "../../components/products/ProductForm";
import { useCreateProduct } from "../../hooks/useProductMutations";
import type { ProductFormValues } from "../../lib/validators/productSchemas";

export default function ProductCreatePage() {
  const nav = useNavigate();
  const mut = useCreateProduct();

  const onSubmit = (values: ProductFormValues) => {
    mut.mutate(values, { onSuccess: (created) => nav(`/products/${created.id}`) });
  };

  return (
    <div>
      <PageHeader title="Create Product" subtitle="Register a new product in CareFlow ERP" />
      {mut.isError && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {(mut.error as any)?.response?.data?.message ?? "Failed to create product"}
        </div>
      )}
      <ProductForm onSubmit={onSubmit} submitting={mut.isPending} onCancel={() => nav("/products")} />
    </div>
  );
}