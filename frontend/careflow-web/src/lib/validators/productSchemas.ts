import { z } from "zod";

export const productFormSchema = z.object({
  productName: z.string().min(2, "Name must be at least 2 characters").max(200),
  categoryId: z.coerce.number().int().positive("Select a category"),
  uomId: z.coerce.number().int().positive("Select a UoM"),
  currencyId: z.coerce.number().int().positive("Select a currency"),
  sku: z.string().max(50).optional().or(z.literal("")),
  manufacturer: z.string().max(150).optional().or(z.literal("")),
  brand: z.string().max(100).optional().or(z.literal("")),
  hsnCode: z.string().max(20).optional().or(z.literal("")),
  description: z.string().max(500).optional().or(z.literal("")),
  listPrice: z.coerce.number().min(0, "Must be >= 0").optional(),
  costPrice: z.coerce.number().min(0, "Must be >= 0").optional(),
  taxPercentage: z.coerce.number().min(0).max(100, "Max 100").optional(),
});

export type ProductFormValues = z.infer<typeof productFormSchema>;