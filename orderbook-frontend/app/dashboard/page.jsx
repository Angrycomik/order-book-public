"use client";
import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import Loading from "@/components/Loading";
import ItemSidebar from "@/components/Dashboard/ItemSidebar";
import OrderBook from "@/components/Dashboard/OrderBook";
import HistoryList from "@/components/Dashboard/HistoryList";
import TradeForm from "@/components/Dashboard/TradeForm";
import { useStompClient } from "@/hooks/useStompClient";

export default function Dashboard() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [selectedItem, setSelectedItem] = useState("AAA");
  const stompClient = useStompClient(user);
  const [lastPrice, setLastPrice] = useState(0);

  useEffect(() => {
    setLastPrice(0);
  }, [selectedItem]);

  useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    }
  }, [loading, user, router]);

  if (loading) {
    <Loading />;
  }

  if (!user) return null;

  return (
    <main className="min-h-screen bg-zinc-950 p-4 md:p-8 font-sans">
      <div className="max-w-7xl mx-auto bg-zinc-900 rounded-lg shadow-2xl overflow-hidden border border-gray">
        <div className="flex items-center justify-between p-4 border-b border-gray bg-[#1e2329]">
          <div className="flex items-center gap-4">
            <span className="text-xl font-bold text-white uppercase">
              {selectedItem}
            </span>
          </div>
          <div className="flex items-center gap-4">
            <div className="text-right">
              <p className="text-[10px] text-gray-400 uppercase">Balance</p>
              <p className="text-sm font-mono font-bold text-emerald-400">
                {user?.balance || 100}
              </p>
            </div>
            <button
              onClick={() => router.push("/account")}
              className="w-8 h-8 rounded-full bg-zinc-700 hover:bg-zinc-600 flex items-center justify-center transition-colors"
              title="Account"
            >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                className="w-4 h-4 text-slate-300"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
              >
                <circle cx="12" cy="8" r="4" />
                <path d="M20 21a8 8 0 1 0-16 0" />
              </svg>
            </button>
          </div>
        </div>

        <div className="grid grid-cols-12 min-h-[600px]">
          <div className="col-span-3 border-r border-gray bg-zinc-900">
            <ItemSidebar onSelect={setSelectedItem} activeItem={selectedItem} />
          </div>

          <div className="col-span-6 flex flex-col bg-zinc-900">
            <div className="px-4 py-2">
              <OrderBook
                assetId={selectedItem}
                stompClient={stompClient}
                lastPrice={lastPrice}
              />
            </div>
            <TradeForm selectedItem={selectedItem} />
          </div>

          <div className="col-span-3 border-l border-gray bg-zinc-900 relative">
            <div className="absolute inset-0 flex flex-col">
              <HistoryList
                assetId={selectedItem}
                stompClient={stompClient}
                onPriceUpdate={setLastPrice}
              />
            </div>
          </div>
        </div>
      </div>
    </main>
  );
}
