import { createBrowserRouter, Navigate } from "react-router-dom";
import AppLayout from "../components/common/AppLayout";
import ProtectedRoute from "../components/auth/ProtectedRoute";

import LoginPage from "../pages/auth/LoginPage";
import ChangePasswordPage from "../pages/auth/ChangePasswordPage";
import AdminUsersPage from "../pages/auth/AdminUsersPage";

import CustomerListPage from "../pages/customers/CustomerListPage";
import CustomerCreatePage from "../pages/customers/CustomerCreatePage";
import CustomerDetailPage from "../pages/customers/CustomerDetailPage";
import CustomerEditPage from "../pages/customers/CustomerEditPage";
import ProductListPage from "../pages/products/ProductListPage";
import ProductCreatePage from "../pages/products/ProductCreatePage";
import ProductDetailPage from "../pages/products/ProductDetailPage";
import ProductEditPage from "../pages/products/ProductEditPage";
import OrderListPage from "../pages/orders/OrderListPage";
import OrderCreatePage from "../pages/orders/OrderCreatePage";
import OrderDetailPage from "../pages/orders/OrderDetailPage";
import OrderEditPage from "../pages/orders/OrderEditPage";
import InventoryListPage from "../pages/inventory/InventoryListPage";
import PurchasingListPage from "../pages/purchasing/PurchasingListPage";
import PoCreatePage from "../pages/purchasing/PoCreatePage";
import PoDetailPage from "../pages/purchasing/PoDetailPage";
import BillingListPage from "../pages/billing/BillingListPage";
import InvoiceCreatePage from "../pages/billing/InvoiceCreatePage";
import InvoiceDetailPage from "../pages/billing/InvoiceDetailPage";
import PricingListPage from "../pages/pricing/PricingListPage";
import PriceRuleCreatePage from "../pages/pricing/PriceRuleCreatePage";
import PriceRuleDetailPage from "../pages/pricing/PriceRuleDetailPage";
import PriceRuleEditPage from "../pages/pricing/PriceRuleEditPage";
import ContractListPage from "../pages/contract/ContractListPage";
import ContractCreatePage from "../pages/contract/ContractCreatePage";
import ContractDetailPage from "../pages/contract/ContractDetailPage";
import ContractEditPage from "../pages/contract/ContractEditPage";

export const router = createBrowserRouter([
  { path: "/login", element: <LoginPage /> },
  { path: "/change-password", element: <ChangePasswordPage /> },
  {
    path: "/",
    element: <ProtectedRoute />,
    children: [
      {
        element: <AppLayout />,
        children: [
          { index: true, element: <Navigate to="/customers" replace /> },
          { path: "customers", element: <CustomerListPage /> },
          { path: "customers/new", element: <CustomerCreatePage /> },
          { path: "customers/:id", element: <CustomerDetailPage /> },
          { path: "customers/:id/edit", element: <CustomerEditPage /> },
          { path: "products", element: <ProductListPage /> },
          { path: "products/new", element: <ProductCreatePage /> },
          { path: "products/:id", element: <ProductDetailPage /> },
          { path: "products/:id/edit", element: <ProductEditPage /> },
          { path: "orders", element: <OrderListPage /> },
          { path: "orders/new", element: <OrderCreatePage /> },
          { path: "orders/:id", element: <OrderDetailPage /> },
          { path: "orders/:id/edit", element: <OrderEditPage /> },
          { path: "inventory", element: <InventoryListPage /> },
          { path: "purchasing", element: <PurchasingListPage /> },
          { path: "purchasing/new", element: <PoCreatePage /> },
          { path: "purchasing/:id", element: <PoDetailPage /> },
          { path: "billing", element: <BillingListPage /> },
          { path: "billing/new", element: <InvoiceCreatePage /> },
          { path: "billing/:id", element: <InvoiceDetailPage /> },
          { path: "pricing", element: <PricingListPage /> },
          { path: "pricing/new", element: <PriceRuleCreatePage /> },
          { path: "pricing/:id", element: <PriceRuleDetailPage /> },
          { path: "pricing/:id/edit", element: <PriceRuleEditPage /> },
          { path: "contracts", element: <ContractListPage /> },
          { path: "contracts/new", element: <ContractCreatePage /> },
          { path: "contracts/:id", element: <ContractDetailPage /> },
          { path: "contracts/:id/edit", element: <ContractEditPage /> },
          { path: "admin/users", element: <AdminUsersPage /> },
        ],
      },
    ],
  },
]);