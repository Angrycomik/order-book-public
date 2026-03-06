const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL;

export const orderbookApi = {
  fetchOrderbook: async (assetId) => {
    const empty = { asks: [], bids: [], lastPrice: 0 };
    const res = await fetch(`${API_BASE_URL}/api/orders/orderbook/${assetId}`, {
      credentials: "include",
    });

    if (res.status === 204) return empty;
    if (!res.ok) throw new Error("Failed to load orderbook");

    const text = await res.text();
    return text ? JSON.parse(text) : empty;
  },

  fetchTradeHistory: async (assetId) => {
    const res = await fetch(`${API_BASE_URL}/api/trades/${assetId}`, {
      credentials: "include",
    });
    if (!res.ok) {
      throw new Error("Failed to retrieve trade history");
    }

    return res.json();
  },

  placeOrder: async (instrument, price, quantity, orderType) => {
    const res = await fetch(`${API_BASE_URL}/api/orders`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        instrument,
        price: parseFloat(price),
        quantity: parseInt(quantity),
        orderType,
      }),
      credentials: "include",
    });

    if (!res.ok) {
      throw new Error("Failed to place order");
    }
    return res;
  },
};
