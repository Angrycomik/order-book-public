import useTradeHistory from "@/hooks/useTradeHistory";
import { formatTime } from "@/utils/formatDate";

export default function HistoryList({ assetId, stompClient, onPriceUpdate }) {
  const trades = useTradeHistory(assetId, stompClient, onPriceUpdate);

  return (
    <div className="flex flex-col p-4 h-full min-h-0">
      <div className="grid grid-cols-3 text-[11px] text-slate-500 font-bold uppercase mb-4 border-b border-slate-800 pb-1">
        <span>Price</span>
        <span className="text-right">Qty</span>
        <span className="text-right">Time</span>
      </div>

      <div className="flex-1 min-h-0 flex flex-col gap-3 overflow-y-auto thin-scroll">
        {trades.map((trade, i) => {
          const isBuy = trade.takerSide === "BUY";
          const qty = trade.quantity;

          const time = formatTime(trade.timestamp);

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
