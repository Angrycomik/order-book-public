export default function OrderRow({ price, qty, type, maxQty }) {
  const isSell = type === "sell";
  const barWidth = `${(qty / maxQty) * 100}%`;

  return (
    <div
      className={`group relative grid grid-cols-3 py-[1px] text-[12px] transition-colors ${isSell ? "hover:bg-red-500/5" : "hover:bg-emerald-500/5"}`}
    >
      <div
        className={`absolute right-0 h-full ${isSell ? "bg-red-500/10" : "bg-emerald-500/10"}`}
        style={{ width: barWidth }}
      />
      <span className={`z-10 ${isSell ? "text-red-500" : "text-emerald-400"}`}>
        {price.toLocaleString("en-US")}
      </span>
      <span className="text-right text-slate-100">{qty}</span>
      <span className="text-right text-slate-500">
        {(price * qty).toLocaleString("en-US")}
      </span>
    </div>
  );
}
