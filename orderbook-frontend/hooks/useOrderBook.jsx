import { useState, useEffect } from "react";
import { orderbookApi } from "../services/api";

export function useOrderBook(assetId, stompClient) {
  const [asks, setAsks] = useState([]);
  const [bids, setBids] = useState([]);

  useEffect(() => {
    setAsks([]);
    setBids([]);

    orderbookApi.fetchOrderbook(assetId)
      .then((data) => {
        setAsks(data.asks || []);
        setBids(data.bids || []);
      })
      .catch((err) => console.error(err));

    if (stompClient?.connected) {
      const subscription = stompClient.subscribe(`/topic/orderbook/${assetId}`, (message) => {
        const data = JSON.parse(message.body);
        setAsks(data.asks || []);
        setBids(data.bids || []);
      });
      return () => subscription.unsubscribe();
    }
  }, [assetId, stompClient]);

  return { asks, bids };
}