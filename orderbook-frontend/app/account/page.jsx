"use client";
import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { orderbookApi } from "@/services/api";
import Loading from "@/components/Loading";
import useAccountData from "@/hooks/useAccountData";

import Pagination from "@/components/Pagination";
import { formatDateTime } from "@/utils/formatDate";

export default function Account() {
  const router = useRouter();
  const { user, loading } = useAuth();

  const {
    activeOrders,
    setActiveOrders,
    ordersPage,
    setOrdersPage,
    ordersTotalPages,
    tradeHistory,
    historyPage,
    setHistoryPage,
    historyTotalPages,
  } = useAccountData(user);

  useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    }
  }, [loading, user, router]);

  const handleCancel = async (id) => {
    if (!confirm("Cancel order?")) return;
    try {
      await orderbookApi.cancelOrder(id);
      setActiveOrders((prev) => prev.filter((o) => o.orderId !== id));
    } catch (err) {
      console.error("Cancel error:", err);
    }
  };

  if (loading) return <Loading />;
  if (!user) return null;

  return (
    <main className="min-h-screen bg-zinc-950 p-4 md:p-8 font-sans text-white">
      <div className="max-w-4xl mx-auto bg-zinc-900 rounded-lg overflow-hidden border border-zinc-800">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-zinc-800 bg-[#1e2329]">
          <div>
            <h1 className="text-2xl font-bold">Account Overview</h1>
            <p className="text-sm text-slate-400">{user.username}</p>
          </div>
          <button
            onClick={() => router.push("/dashboard")}
            className="text-sm text-slate-400 hover:text-slate-300 transition-colors "
          >
            Back to Dashboard
          </button>
        </div>

        <div className="p-6 space-y-8">
          {/* Active orders*/}
          <section>
            <div className="flex items-center mb-4 space-x-2">
              <h2 className="text-lg font-semibold">Active Orders</h2>
            </div>
            <div className="overflow-x-auto rounded-md border border-zinc-800">
              <table className="w-full text-sm text-left [&_th]:px-4 [&_th]:py-3 [&_td]:px-4 [&_td]:py-4">
                <thead className="bg-[#1e2329] text-slate-400 uppercase text-xs">
                  <tr>
                    <th>Instrument</th>
                    <th>Type</th>
                    <th>Price</th>
                    <th>Qty</th>
                    <th>Status</th>
                    <th className="text-right">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {activeOrders.map((order, i) => (
                    <tr
                      key={order.orderId ?? i}
                      className="hover:bg-zinc-800/50 transition-colors"
                    >
                      <td className="font-medium">{order.instrument}</td>
                      <td
                        className={`font-bold ${order.type === "BUY" ? "text-green-500" : "text-red-500"}`}
                      >
                        {order.type}
                      </td>
                      <td>{order.price.toLocaleString()}</td>
                      <td>{order.quantity}</td>
                      <td>{order.status}</td>
                      <td className="text-right space-x-3">
                        <button
                          onClick={() => handleCancel(order.orderId)}
                          className="text-red-500 hover:text-red-400 transition-colors font-medium"
                        >
                          Cancel
                        </button>
                      </td>
                    </tr>
                  ))}
                  {activeOrders.length === 0 && (
                    <tr>
                      <td
                        colSpan={6}
                        className="text-center !py-8 text-slate-500"
                      >
                        No active orders
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <Pagination
              page={ordersPage}
              totalPages={ordersTotalPages}
              onPageChange={setOrdersPage}
            />
          </section>
          <section>
            <div className="flex items-center mb-4 space-x-2">
              <h2 className="text-lg font-semibold">Trade History</h2>
            </div>
            <div className="overflow-x-auto rounded-md border border-zinc-800">
              <table className="w-full text-sm text-left [&_th]:px-4 [&_th]:py-3 [&_td]:px-4 [&_td]:py-4">
                <thead className="bg-[#1e2329] text-slate-400 uppercase text-xs">
                  <tr>
                    <th>Instrument</th>
                    <th>Side</th>
                    <th>Price</th>
                    <th>Filled</th>
                    <th className="text-right">Time</th>
                  </tr>
                </thead>
                <tbody>
                  {tradeHistory.map((trade, i) => (
                    <tr key={trade.tradeId ?? i} className="text-slate-300">
                      <td className="font-medium text-white">
                        {trade.instrument}
                      </td>
                      <td
                        className={`font-bold ${trade.side === "BUY" ? "text-green-500" : "text-red-500"}`}
                      >
                        {trade.side}
                      </td>
                      <td>{trade.price.toLocaleString()}</td>
                      <td>{trade.quantity}</td>
                      <td className="text-right text-xs text-slate-500">
                        {formatDateTime(trade.timestamp)}
                      </td>
                    </tr>
                  ))}
                  {tradeHistory.length === 0 && (
                    <tr>
                      <td
                        colSpan={6}
                        className="text-center !py-8 text-slate-500"
                      >
                        No trade history
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <Pagination
              page={historyPage}
              totalPages={historyTotalPages}
              onPageChange={setHistoryPage}
            />
          </section>
        </div>
      </div>
    </main>
  );
}
