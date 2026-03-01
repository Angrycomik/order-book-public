"use client";

export default function HistoryList() {
  const trades = [
    { time: "22:20:03", price: "105.50", qty: 2, isUp: true },
    { time: "22:20:01", price: "104.20", qty: 10, isUp: false },
    { time: "22:19:58", price: "108.00", qty: 1, isUp: true },
  ];

  return (
    <div className="flex flex-col p-4">
      <div className="grid grid-cols-3 text-[11px] text-slate-500 font-bold uppercase mb-4 border-b border-slate-800 pb-1">
        <span>Price</span>
        <span className="text-right">Qty</span>
        <span className="text-right">Time</span>
      </div>

      <div className="flex flex-col gap-3">
        {trades.map((trade, i) => (
          <div key={i} className="grid grid-cols-3 text-[12px]">
            <span
              className={`font-medium ${trade.isUp ? "text-emerald-400" : "text-red-500"}`}
            >
              {trade.price}
            </span>
            <span className="text-right text-slate-100">{trade.qty}</span>
            <span className="text-right text-slate-500 font-mono">
              {trade.time}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}
