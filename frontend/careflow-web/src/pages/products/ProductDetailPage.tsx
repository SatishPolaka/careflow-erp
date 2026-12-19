import { useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import StatusBadge from "../../components/common/StatusBadge";
import Loader from "../../components/common/Loader";
import ProductStatusDialog from "../../components/products/ProductStatusDialog";
import { useProduct } from "../../hooks/useProduct";

export default function ProductDetailPage() {
  const { id } = useParams();
  const productId = Number(id);
  const nav = useNavigate();
  const { data, isLoading } = useProduct(productId);
  const [statusOpen, setStatusOpen] = useState(false);

  if (isLoading) return <Loader />;
  if (!data) return <div className="text-red-600">Product not found.</div>;

  return (
    <div>
      <PageHeader
        title={data.productName}
        subtitle={`${data.productCode} Â· ${data.category.categoryName}`}
        actions={
          <>
            <button onClick={() => setStatusOpen(true)} className="px-3 py-2 text-sm border rounded">Change Status</button>
            <button onClick={() => nav(`/products/${productId}/edit`)} className="px-3 py-2 text-sm bg-blue-600 text-white rounded">Edit</button>
            <Link to="/products" className="px-3 py-2 text-sm border rounded">Back</Link>
          </>
        }
      />

      <div className="bg-white border rounded-lg p-5 grid grid-cols-2 gap-4 text-sm mb-6">
        <div><span className="text-slate-500">Status: </span><StatusBadge status={data.productStatus} /></div>
        <div><span className="text-slate-500">SKU: </span>{data.sku ?? "â€”"}</div>
        <div><span className="text-slate-500">Category: </span>{data.category.categoryName}</div>
        <div><span className="text-slate-500">UoM: </span>{data.uom.uomCode} ({data.uom.uomName})</div>
        <div><span className="text-slate-500">Currency: </span>{data.currency.currencyCode} ({data.currency.currencySymbol})</div>
        <div><span className="text-slate-500">Manufacturer: </span>{data.manufacturer ?? "â€”"}</div>
        <div><span className="text-slate-500">Brand: </span>{data.brand ?? "â€”"}</div>
        <div><span className="text-slate-500">HSN: </span>{data.hsnCode ?? "â€”"}</div>
        <div><span className="text-slate-500">List Price: </span>{data.listPrice.toLocaleString()}</div>
        <div><span className="text-slate-500">Cost Price: </span>{data.costPrice.toLocaleString()}</div>
        <div><span className="text-slate-500">Tax: </span>{data.taxPercentage}%</div>
        <div><span className="text-slate-500">Created: </span>{new Date(data.createdAt).toLocaleString()}</div>
        <div className="col-span-2"><span className="text-slate-500">Description: </span>{data.description ?? "â€”"}</div>
      </div>

      <ProductStatusDialog
        productId={productId}
        currentStatus={data.productStatus}
        open={statusOpen}
        onClose={() => setStatusOpen(false)}
      />
    </div>
  );
}