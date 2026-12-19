export interface CustomerType { id: number; typeCode: string; typeName: string; }
export interface Currency { id: number; currencyCode: string; currencyName: string; currencySymbol: string; decimalPlaces: number; }
export interface Contact { id: number; contactName: string; designation: string | null; department: string | null; email: string | null; phone: string | null; contactType: string; isPrimary: boolean; isActive: boolean; }
export interface Address { id: number; addressName: string | null; addressType: string; addressLine1: string; addressLine2: string | null; city: string; state: string; country: string; postalCode: string; isDefault: boolean; isActive: boolean; }
export interface Branch { id: number; branchCode: string; branchName: string; branchManager: string | null; phone: string | null; email: string | null; addressId: number | null; isActive: boolean; }
export interface CustomerSummary { id: number; customerNumber: string; customerName: string; customerType: CustomerType; currency: Currency; primaryEmail: string | null; primaryPhone: string | null; accountStatus: string; }
export interface CustomerDetail extends CustomerSummary {
  registrationNumber: string | null; taxIdentificationNumber: string | null; website: string | null;
  paymentTerms: string | null; creditLimit: number; createdAt: string; updatedAt: string;
  contacts: Contact[]; addresses: Address[]; branches: Branch[];
}
export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string; }
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean; }
export interface SystemSettings { baseCurrency: string; organisationName: string; defaultCountry: string; }
export interface CreateCustomerRequest {
  customerName: string; customerTypeId: number; currencyId: number;
  registrationNumber?: string; taxIdentificationNumber?: string;
  primaryEmail?: string; primaryPhone?: string; website?: string;
  paymentTerms?: string; creditLimit?: number;
}
export interface CustomerListParams {
  page?: number; size?: number; sort?: string; search?: string;
  status?: string; customerTypeId?: number; currencyId?: number;
}