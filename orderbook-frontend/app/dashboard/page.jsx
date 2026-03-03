"use client";
import React, { useState, useEffect } from "react";
import ItemSidebar from "@/components/ItemSidebar";
import OrderBook from "@/components/OrderBook";
import HistoryList from "@/components/HistoryList";
import TradeForm from "@/components/TradeForm";
import { authApi } from "@/services/auth";

export default function Dashboard() {
  const [selectedItem, setSelectedItem] = useState("AAA");
  const [user, setUser] = useState(null);

  useEffect(() => {
    const checkUser = async () => {
      try {
        const data = await authApi.me();
        setUser(data);
      } catch (err) {
        await authApi.logout();
        setUser(null);
      }
    };

    checkUser();
  }, []);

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
              <OrderBook assetId={selectedItem} />
            </div>
            <TradeForm selectedItem={selectedItem} />
          </div>

          <div className="col-span-3 border-l border-gray bg-zinc-900">
            <HistoryList selectedItem={selectedItem} />
          </div>
        </div>
      </div>
    </main>
  );
}
