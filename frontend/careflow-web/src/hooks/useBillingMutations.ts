import { useMutation, useQueryClient } from "@tanstack/react-query";
import { billingApi } from "../api/billingApi";
import type { CreateInvoiceRequest, CreateFromOrderRequest, PaymentRequest } from "../types/billing";

export function useCreateInvoice() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateInvoiceRequest) => billingApi.create(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["invoices"] });
      qc.invalidateQueries({ queryKey: ["billingSummary"] });
    },
  });
}

export function useCreateFromOrder() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ orderId, payload }: { orderId: number; payload: CreateFromOrderRequest }) =>
      billingApi.createFromOrder(orderId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["invoices"] });
      qc.invalidateQueries({ queryKey: ["billingSummary"] });
    },
  });
}

export function useChangeInvoiceStatus(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ status, remarks, changedBy }: { status: string; remarks?: string; changedBy?: number }) =>
      billingApi.changeStatus(id, status, remarks, changedBy),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["invoices"] });
      qc.invalidateQueries({ queryKey: ["invoice", id] });
      qc.invalidateQueries({ queryKey: ["billingSummary"] });
    },
  });
}

export function useRecordPayment(invoiceId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: PaymentRequest) => billingApi.recordPayment(invoiceId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["invoices"] });
      qc.invalidateQueries({ queryKey: ["invoice", invoiceId] });
      qc.invalidateQueries({ queryKey: ["billingSummary"] });
    },
  });
}