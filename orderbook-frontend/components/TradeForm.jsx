"use client";
import React, { useState } from "react";
import { orderbookApi } from "../services/api";

export default function TradeForm({ selectedItem }) {
  const [price, setPrice] = useState("");
  const [quantity, setQuantity] = useState("");

  const placeOrder = async (type) => {
    if (!price || !quantity) return;

    try {
      await orderbookApi.placeOrder(selectedItem, price, quantity, type);
      setPrice("");
      setQuantity("");
    } catch (err) {
      console.log(err);
    }
  };

  return (
    <div className="p-4 bg-zinc-900 border-t border-gray-700 flex gap-4 items-end">
      <div className="flex-1">
        <p className="text-[10px] text-gray-400 uppercase mb-1">Price</p>
        <input
          type="number"
          min="0"
          value={price}
          onChange={(e) => setPrice(e.target.value)}
          className="w-full bg-zinc-900 border border-gray-700 rounded p-2 text-sm text-white focus:outline-none focus:border-emerald-500"
          placeholder="0.00"
        />
      </div>
      <div className="flex-1">
        <p className="text-[10px] text-gray-400 uppercase mb-1">Amount</p>
        <input
          type="number"
          min="0"
          value={quantity}
          onChange={(e) => setQuantity(e.target.value)}
          className="w-full bg-zinc-900 border border-gray-700 rounded p-2 text-sm text-white focus:outline-none focus:border-emerald-500"
          placeholder="0"
        />
      </div>
      <div className="flex gap-2">
        <button
          onClick={() => placeOrder("BUY")}
          className="bg-emerald-500 hover:bg-emerald-600 text-white font-bold py-2 px-6 rounded text-sm transition-colors"
        >
          BUY
        </button>
        <button
          onClick={() => placeOrder("SELL")}
          className="bg-red-500 hover:bg-red-600 text-white font-bold py-2 px-6 rounded text-sm transition-colors"
        >
          SELL
        </button>
      </div>
    </div>
  );
}
