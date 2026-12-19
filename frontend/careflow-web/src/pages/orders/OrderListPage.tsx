import { useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../../components/common/PageHeader";
import OrderSummaryCards from "../../components/orders/OrderSummaryCards";
import OrderFilters from "../../components/orders/OrderFilters";
import OrderTable from "../../components/orders/OrderTable";
import Loader from "../../components/common/Loader";
import { useOrders, useOrderSummary } from "../../hooks/useOrders";

export default function OrderListPage() {
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [dateFrom, setDateFrom] = useState("");
  const [dateTo, setDateTo] = useState("");
  const [page, setPage] = useState(0);

  const { data: summary } = useOrderSummary();
  const { data, isLoading } = useOrders({
    search: search || undefined,
    status: status || undefined,
    dateFrom: dateFrom || undefined,
    dateTo: dateTo || undefined,
    page,
    size: 20,
    sort: "orderDate,desc",
  });

  return (
    <div>
      <PageHeader
        title="Order Management"
        subtitle="Manage customer orders and order lifecycle"
        actions={<Link to="/orders/new" className="px-4 py-2 text-sm bg-blue-600 text-white rounded">+ New Order</Link>}
      />
      <OrderSummaryCards data={summary} />
      <OrderFilters
        search={search} status={status} dateFrom={dateFrom} dateTo={dateTo}
        onChange={(patch) => {
          if (patch.search !== undefined) { setSearch(patch.search); setPage(0); }
          if (patch.status !== undefined) { setStatus(patch.status); setPage(0); }
          if (patch.dateFrom !== undefined) { setDateFrom(patch.dateFrom); setPage(0); }
          if (patch.dateTo !== undefined) { setDateTo(patch.dateTo); setPage(0); }
        }}
        onReset={() => { setSearch(""); setStatus(""); setDateFrom(""); setDateTo(""); setPage(0); }}
      />
      {isLoading ? <Loader /> : <OrderTable rows={data?.content ?? []} />}
      {data && data.totalPages > 1 && (
        <div className="flex justify-between items-center mt-4 text-sm">
          <div className="text-slate-500">Page {data.page + 1} of {data.totalPages} â€” {data.totalElements} total</div>
          <div className="flex gap-2">
            <button disabled={data.first} onClick={() => setPage((p) => Math.max(0, p - 1))}
              className="px-3 py-1.5 border rounded disabled:opacity-40">Prev</button>
            <button disabled={data.last} onClick={() => setPage((p) => p + 1)}
              className="px-3 py-1.5 border rounded disabled:opacity-40">Next</button>
          </div>
        </div>
      )}
    </div>
  );
}