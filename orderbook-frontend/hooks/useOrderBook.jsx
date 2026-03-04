import { useState, useEffect } from "react";
import { orderbookApi } from "../services/api";

export function useOrderBook(assetId, stompClient) {
  const [asks, setAsks] = useState([]);
  const [bids, setBids] = useState([]);
  const [lastPrice, setLastPrice] = useState(0);

  useEffect(() => {
    setAsks([]);
    setBids([]);
    setLastPrice(0);

    orderbookApi.fetchOrderbook(assetId)
      .then((data) => {
        setAsks(data.asks || []);
        setBids(data.bids || []);
        setLastPrice(data.lastPrice || 0);
      })
      .catch((err) => console.error(err));

    if (stompClient?.connected) {
      const subscription = stompClient.subscribe(`/topic/orderbook/${assetId}`, (message) => {
        const data = JSON.parse(message.body);
        setAsks(data.asks || []);
        setBids(data.bids || []);
        setLastPrice(data.lastPrice || 0);
      });
      return () => subscription.unsubscribe();
    }
  }, [assetId, stompClient]);

  return { asks, bids, lastPrice };
}