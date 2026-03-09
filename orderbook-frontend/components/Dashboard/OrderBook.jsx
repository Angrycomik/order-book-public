"use client";
import OrderRow from "@/components/Dashboard/OrderRow";
import { useOrderBook } from "../../hooks/useOrderBook";

export default function OrderBook({ assetId, stompClient, lastPrice }) {
  const { asks, bids } = useOrderBook(assetId, stompClient);

  const realMax = Math.max(...[...asks, ...bids].map((o) => o.quantity || 0));
  const displayMax = Math.max(100, realMax);

  return (
    <div className="flex flex-col h-[600px] font-sans bg-slate p-2">
      <div className="grid grid-cols-3 text-[11px] text-slate-500 font-bold uppercase mb-2 py-1 border-b border-slate-800">
        <span>Price</span>
        <span className="text-right">Qty</span>
        <span className="text-right">Total</span>
      </div>

      <span className="text-[10px] text-slate-500 uppercase font-bold">
        Sell
      </span>
      <div className="flex-1 flex flex-col overflow-hidden">
        {[...asks]
          .sort((a, b) => b.price - a.price)
          .map((order, i) => (
            <OrderRow
              key={`ask-${i}`}
              price={order.price}
              qty={order.quantity}
              type="sell"
              maxQty={displayMax}
            />
          ))}
      </div>

      <div className="flex items-center justify-between my-4 bg-slate-800/40 p-3 rounded border border-slate-800">
        <span className="text-[10px] text-slate-500 uppercase font-bold">
          Last Price
        </span>
        <span className="text-xl font-bold text-emerald-400 w-full text-center pr-12">
          {lastPrice ? lastPrice.toFixed(2) : "---"}
        </span>
      </div>

      <span className="text-[10px] text-slate-500 uppercase font-bold">
        Buy
      </span>
      <div className="flex-1 overflow-hidden">
        {[...bids]
          .sort((a, b) => b.price - a.price)
          .map((order, i) => (
            <OrderRow
              key={`bid-${i}`}
              price={order.price}
              qty={order.quantity}
              type="buy"
              maxQty={displayMax}
            />
          ))}
      </div>
    </div>
  );
}
