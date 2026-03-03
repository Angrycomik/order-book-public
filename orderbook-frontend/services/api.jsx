const API_BASE_URL = "http://localhost:8081/api";

export const orderbookApi = {
  fetchOrderbook: async (assetId) => {
    const res = await fetch(`${API_BASE_URL}/orders/orderbook/${assetId}`, {
      credentials: "include",
    });
    if (!res.ok) {
      throw new Error("Failed to load orderbook");
    }
    return res.json();
  },

  placeOrder: async (instrument, price, quantity, orderType) => {
    const res = await fetch(`${API_BASE_URL}/orders`, {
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
