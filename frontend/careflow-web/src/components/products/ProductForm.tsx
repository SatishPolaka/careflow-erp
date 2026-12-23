import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import type { z } from "zod";
import { productFormSchema, type ProductFormValues } from "../../lib/validators/productSchemas";
import { useProductCategories, useUnitsOfMeasure, useProductCurrencies } from "../../hooks/useProductLookups";
import type { ProductDetail } from "../../types/product";

interface Props {
  initial?: ProductDetail;
  onSubmit: (values: ProductFormValues) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

export default function ProductForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const { data: categories = [] } = useProductCategories();
  const { data: uoms = [] } = useUnitsOfMeasure();
  const { data: currencies = [] } = useProductCurrencies();

  const { register, handleSubmit, formState: { errors } } = useForm<
    z.input<typeof productFormSchema>,
    undefined,
    ProductFormValues
  >({
    resolver: zodResolver(productFormSchema),
    defaultValues: initial
      ? {
          productName: initial.productName,
          categoryId: initial.category.id,
          uomId: initial.uom.id,
          currencyId: initial.currency.id,
          sku: initial.sku ?? "",
          manufacturer: initial.manufacturer ?? "",
          brand: initial.brand ?? "",
          hsnCode: initial.hsnCode ?? "",
          description: initial.description ?? "",
          listPrice: initial.listPrice,
          costPrice: initial.costPrice,
          taxPercentage: initial.taxPercentage,
        }
      : {
          productName: "", categoryId: 0, uomId: 0, currencyId: 0,
          sku: "", manufacturer: "", brand: "", hsnCode: "", description: "",
          listPrice: 0, costPrice: 0, taxPercentage: 0,
        },
  });

  const field = (label: string, node: React.ReactNode, err?: string) => (
    <div>
      <label className="block text-xs text-slate-500 mb-1">{label}</label>
      {node}
      {err && <p className="text-xs text-red-600 mt-1">{err}</p>}
    </div>
  );

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="bg-white border rounded-lg p-6 space-y-6 max-w-3xl">
      <h2 className="text-lg font-semibold">Product Information</h2>
      <div className="grid grid-cols-2 gap-4">
        {field("Product Name *", <input {...register("productName")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.productName?.message)}
        {field("Category *",
          <select {...register("categoryId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.categoryName}</option>)}
          </select>, errors.categoryId?.message)}
        {field("Unit of Measure *",
          <select {...register("uomId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {uoms.map((u) => <option key={u.id} value={u.id}>{u.uomCode} - {u.uomName}</option>)}
          </select>, errors.uomId?.message)}
        {field("Currency *",
          <select {...register("currencyId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {currencies.map((c) => <option key={c.id} value={c.id}>{c.currencyCode} - {c.currencyName}</option>)}
          </select>, errors.currencyId?.message)}
        {field("SKU", <input {...register("sku")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Manufacturer", <input {...register("manufacturer")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Brand", <input {...register("brand")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("HSN Code", <input {...register("hsnCode")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("List Price", <input type="number" step="0.01" {...register("listPrice")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.listPrice?.message)}
        {field("Cost Price", <input type="number" step="0.01" {...register("costPrice")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.costPrice?.message)}
        {field("Tax %", <input type="number" step="0.01" {...register("taxPercentage")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.taxPercentage?.message)}
      </div>
      {field("Description", <textarea {...register("description")} rows={3} className="w-full border rounded px-3 py-1.5 text-sm" />)}
      <div className="flex justify-end gap-3 pt-2 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={submitting} className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Product"}
        </button>
      </div>
    </form>
  );
}