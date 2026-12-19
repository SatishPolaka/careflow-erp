import { createBrowserRouter, Navigate } from "react-router-dom";
import AppLayout from "../components/common/AppLayout";
import CustomerListPage from "../pages/customers/CustomerListPage";
import CustomerCreatePage from "../pages/customers/CustomerCreatePage";
import CustomerDetailPage from "../pages/customers/CustomerDetailPage";
import CustomerEditPage from "../pages/customers/CustomerEditPage";
import ProductListPage from "../pages/products/ProductListPage";
import ProductCreatePage from "../pages/products/ProductCreatePage";
import ProductDetailPage from "../pages/products/ProductDetailPage";
import ProductEditPage from "../pages/products/ProductEditPage";

export const router = createBrowserRouter([
  {
    path: "/",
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
    ],
  },
]);