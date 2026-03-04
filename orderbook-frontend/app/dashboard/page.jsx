"use client";
import React, { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import ItemSidebar from "@/components/ItemSidebar";
import OrderBook from "@/components/OrderBook";
import HistoryList from "@/components/HistoryList";
import TradeForm from "@/components/TradeForm";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

export default function Dashboard() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [selectedItem, setSelectedItem] = useState("AAA");
  const [stompClient, setStompClient] = useState(null);
  const [lastPrice, setLastPrice] = useState(0);

  useEffect(() => {
    setLastPrice(0);
  }, [selectedItem]);

  useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    }
  }, [loading, user, router]);

  useEffect(() => {
    if (!user) return;
    const socket = new SockJS("http://localhost:8081/ws-orderbook");
    const client = new Client({
      webSocketFactory: () => socket,
      onConnect: () => setStompClient(client),
    });
    client.activate();
    return () => client.deactivate();
  }, [user]);

  if (loading) {
    return (
      <div className="min-h-screen bg-zinc-950 flex items-center justify-center">
        <div className="text-white text-xl animate-pulse">
          Checking session…
        </div>
      </div>
    );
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
          <div className="flex gap-8">
            <div className="text-right">
              <p className="text-[10px] text-gray-400 uppercase">Balance</p>
              <p className="text-sm font-mono font-bold text-emerald-400">
                {user?.balance || 100}
              </p>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-12 min-h-[600px]">
          <div className="col-span-3 border-r border-gray bg-zinc-900">
            <ItemSidebar onSelect={setSelectedItem} activeItem={selectedItem} />
          </div>

          <div className="col-span-6 flex flex-col bg-zinc-900">
            <div className="px-4 py-2">
              <OrderBook assetId={selectedItem} stompClient={stompClient} lastPrice={lastPrice} />
            </div>
            <TradeForm selectedItem={selectedItem} />
          </div>

          <div className="col-span-3 border-l border-gray bg-zinc-900">
            <HistoryList assetId={selectedItem} stompClient={stompClient} onPriceUpdate={setLastPrice} />
          </div>
        </div>
      </div>
    </main>
  );
}
