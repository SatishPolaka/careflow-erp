import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import type { z } from "zod";
import { customerFormSchema, type CustomerFormValues } from "../../lib/validators/customerSchemas";
import { useCustomerTypes, useCurrencies } from "../../hooks/useLookups";
import type { CustomerDetail } from "../../types/customer";

interface Props {
  initial?: CustomerDetail;
  onSubmit: (values: CustomerFormValues) => void;
  submitting?: boolean;
  onCancel?: () => void;
}

export default function CustomerForm({ initial, onSubmit, submitting, onCancel }: Props) {
  const { data: types = [] } = useCustomerTypes();
  const { data: currencies = [] } = useCurrencies();

  const { register, handleSubmit, formState: { errors } } = useForm<
    z.input<typeof customerFormSchema>,
    undefined,
    CustomerFormValues
  >({
    resolver: zodResolver(customerFormSchema),
    defaultValues: initial
      ? {
          customerName: initial.customerName,
          customerTypeId: initial.customerType.id,
          currencyId: initial.currency.id,
          registrationNumber: initial.registrationNumber ?? "",
          taxIdentificationNumber: initial.taxIdentificationNumber ?? "",
          primaryEmail: initial.primaryEmail ?? "",
          primaryPhone: initial.primaryPhone ?? "",
          website: initial.website ?? "",
          paymentTerms: initial.paymentTerms ?? "",
          creditLimit: initial.creditLimit,
        }
      : {
          customerName: "",
          customerTypeId: 0,
          currencyId: 0,
          registrationNumber: "",
          taxIdentificationNumber: "",
          primaryEmail: "",
          primaryPhone: "",
          website: "",
          paymentTerms: "",
          creditLimit: 0,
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
      <h2 className="text-lg font-semibold">Basic Information</h2>
      <div className="grid grid-cols-2 gap-4">
        {field("Customer Name *", <input {...register("customerName")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.customerName?.message)}
        {field("Customer Type *",
          <select {...register("customerTypeId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {types.map((t) => <option key={t.id} value={t.id}>{t.typeName}</option>)}
          </select>, errors.customerTypeId?.message)}
        {field("Currency *",
          <select {...register("currencyId")} className="w-full border rounded px-3 py-1.5 text-sm">
            <option value={0}>Select...</option>
            {currencies.map((c) => <option key={c.id} value={c.id}>{c.currencyCode} - {c.currencyName}</option>)}
          </select>, errors.currencyId?.message)}
        {field("Registration Number", <input {...register("registrationNumber")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Tax ID", <input {...register("taxIdentificationNumber")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Primary Email", <input {...register("primaryEmail")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.primaryEmail?.message)}
        {field("Primary Phone", <input {...register("primaryPhone")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Website", <input {...register("website")} className="w-full border rounded px-3 py-1.5 text-sm" />)}
        {field("Payment Terms", <input {...register("paymentTerms")} className="w-full border rounded px-3 py-1.5 text-sm" placeholder="NET_30" />)}
        {field("Credit Limit", <input type="number" step="0.01" {...register("creditLimit")} className="w-full border rounded px-3 py-1.5 text-sm" />, errors.creditLimit?.message)}
      </div>
      <div className="flex justify-end gap-3 pt-2 border-t">
        {onCancel && <button type="button" onClick={onCancel} className="px-4 py-2 text-sm border rounded">Cancel</button>}
        <button type="submit" disabled={submitting} className="px-4 py-2 text-sm bg-blue-600 text-white rounded disabled:opacity-50">
          {submitting ? "Saving..." : "Save Customer"}
        </button>
      </div>
    </form>
  );
}