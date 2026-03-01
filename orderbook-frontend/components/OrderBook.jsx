"use client";
import OrderRow from "@/components/OrderRow";

export default function OrderBook() {
  const asks = [
    { price: 205, qty: 29 }, { price: 200, qty: 20 },
    { price: 195, qty: 20 }, { price: 190, qty: 27 },
    { price: 185, qty: 19 }, { price: 180, qty: 2 }
  ];

  const bids = [
    { price: 100, qty: 2 }, { price: 95, qty: 8 },
    { price: 90, qty: 44 }, { price: 85, qty: 12 },
    { price: 80, qty: 42 }, { price: 75, qty: 49 }
  ];

  const realMax = Math.max(...[...asks, ...bids].map(o => o.qty));
  const displayMax = Math.max(50, realMax);

    return (
    <div className="flex flex-col h-[600px] font-sans bg-slate p-2">
      <div className="grid grid-cols-3 text-[11px] text-slate-500 font-bold uppercase mb-2 py-1 border-b border-slate-800">
        <span>Price</span>
        <span className="text-right">Qty</span>
        <span className="text-right">Total</span>
      </div>

      <span className="text-[10px] text-slate-500 uppercase font-bold">Sell</span>
      <div className="flex-1 flex flex-col overflow-hidden">
        {asks.map((order, i) => (
          <OrderRow key={`ask-${i}`} {...order} type="sell" maxQty={displayMax} />
        ))}
      </div>

      <div className="flex items-center justify-between my-4 bg-slate-800/40 p-3 rounded border border-slate-800">
        <span className="text-[10px] text-slate-500 uppercase font-bold">Last Price</span>
        <span className="text-xl font-bold text-emerald-400 w-full text-center pr-12">105.00</span>
      </div>

      <span className="text-[10px] text-slate-500 uppercase font-bold">Buy</span>
      <div className="flex-1 overflow-hidden">
        {bids.map((order, i) => (
          <OrderRow key={`bid-${i}`} {...order} type="buy" maxQty={displayMax} />
        ))}
      </div>
    </div>
  );
}