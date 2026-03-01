"use client";
import React, { useState } from "react";

export default function ItemSidebar({ onSelect, activeItem }) {
  const items = ["AAA", "BBB", "CCC", "DDD"];
  const [search, setSearch] = useState("");
  const styled = items.filter((i) =>
    i.toLowerCase().includes(search.toLowerCase()),
  );

  return (
    <div className="flex flex-col h-full p-4">
      <input
        type="text"
        placeholder="Search..."
        className="bg-slate border border-slate-500 rounded p-2 text-sm text-white mb-6 focus:outline-none focus:border-blue-500"
        onChange={(e) => setSearch(e.target.value)}
      />
      <div className="space-y-1">
        {styled.map((item) => (
          <button
            key={item}
            onClick={() => onSelect(item)}
            className={`w-full text-left p-3 rounded text-sm transition-all ${
              activeItem === item
                ? "bg-slate-800 text-sky-400 border-l-4 border-sky-500"
                : "text-slate-300 hover:bg-slate-800 hover:text-slate-200"
            }`}
          >
            {item}
          </button>
        ))}
      </div>
    </div>
  );
}
