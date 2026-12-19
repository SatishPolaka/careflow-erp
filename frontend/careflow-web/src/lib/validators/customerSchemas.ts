import { z } from "zod";

export const customerFormSchema = z.object({
  customerName: z.string().min(2, "Name must be at least 2 characters").max(200),
  customerTypeId: z.coerce.number().int().positive("Select a customer type"),
  currencyId: z.coerce.number().int().positive("Select a currency"),
  registrationNumber: z.string().max(100).optional().or(z.literal("")),
  taxIdentificationNumber: z.string().max(100).optional().or(z.literal("")),
  primaryEmail: z.string().email("Invalid email").optional().or(z.literal("")),
  primaryPhone: z.string().max(30).optional().or(z.literal("")),
  website: z.string().max(255).optional().or(z.literal("")),
  paymentTerms: z.string().max(50).optional().or(z.literal("")),
  creditLimit: z.coerce.number().min(0, "Credit limit cannot be negative").optional(),
});

export type CustomerFormValues = z.infer<typeof customerFormSchema>;