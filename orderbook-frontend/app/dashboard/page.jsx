"use client";
import React, { useState } from "react";
import ItemSidebar from "@/components/ItemSidebar";
import OrderBook from "@/components/OrderBook";
import HistoryList from "@/components/HistoryList";

export default function Dashboard() {
  const [selectedItem, setSelectedItem] = useState("AAA");

  return (
    <main className="min-h-screen bg-zinc-950 p-4 md:p-8 font-sans">
      <div className="max-w-7xl mx-auto bg-[#161a1e] rounded-lg shadow-2xl overflow-hidden border border-[#2b3139]">
        <div className="flex items-center justify-between p-4 border-b border-gray bg-[#1e2329]">
          <div className="flex items-center gap-4">
            <span className="text-xl font-bold text-white uppercase">
              {selectedItem}
            </span>
          </div>
          <div className="flex gap-8">
            <div className="text-right">
              <p className="text-[10px] text-gray-400 uppercase">Balance</p>
              <p className="text-sm font-mono font-bold text-emerald-400">100</p>
            </div>
          </div>
        </div>
        <div className="grid grid-cols-12 min-h-[600px]">
          <div className="col-span-3 border-r border-gray bg-[#161a1e]">
            <ItemSidebar onSelect={setSelectedItem} activeItem={selectedItem} />
          </div>
          <div className="col-span-6 px-4 py-2">
            <OrderBook />
          </div>
          <div className="col-span-3 border-l border-gray bg-[#161a1e]">
            <HistoryList />
          </div>
        </div>
      </div>
    </main>
  );
}
