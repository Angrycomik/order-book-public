import React from "react";
import useTradeHistory from "@/hooks/useTradeHistory";

export default function HistoryList({ assetId, stompClient, onPriceUpdate }) {
  const trades = useTradeHistory(assetId, stompClient, onPriceUpdate);

  return (
    <div className="flex flex-col p-4">
      <div className="grid grid-cols-3 text-[11px] text-slate-500 font-bold uppercase mb-4 border-b border-slate-800 pb-1">
        <span>Price</span>
        <span className="text-right">Qty</span>
        <span className="text-right">Time</span>
      </div>

      <div className="flex flex-col gap-3">
        {trades.map((trade, i) => {
          const isBuy = trade.takerSide === "BUY";
          const qty = trade.quantity;

          const date = new Date(trade.timestamp);
          const time = date.toLocaleTimeString("en-US", {
            hour: "2-digit",
            minute: "2-digit",
            second: "2-digit",
          });

          return (
            <div key={i} className="grid grid-cols-3 text-[12px]">
              <span
                className={`font-medium ${isBuy ? "text-emerald-400" : "text-red-500"}`}
              >
                {trade.price}
              </span>
              <span className="text-right text-slate-100">{qty}</span>
              <span className="text-right text-slate-500 font-mono">
                {time}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}
