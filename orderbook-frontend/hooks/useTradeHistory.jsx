import { useState, useEffect } from "react";
import { orderbookApi } from "@/services/api";

export default function useTradeHistory(assetId, stompClient, onPriceUpdate) {
  const [trades, setTrades] = useState([]);

  useEffect(() => {
    if (!assetId) return setTrades([]);

    orderbookApi.fetchTradeHistory(assetId)
      .then((data) => {
        setTrades(data);
        if (data?.[0]) onPriceUpdate(data[0].price);
      })
      .catch(() => setTrades([]));

    if (stompClient?.connected) {
      const subscription = stompClient.subscribe(`/topic/trades/${assetId}`, (message) => {
        const data = JSON.parse(message.body);
        setTrades((prevTrades) => [data, ...prevTrades]);
        onPriceUpdate?.(data.price);
      });
      return () => subscription.unsubscribe();
    }
  }, [assetId, stompClient, onPriceUpdate]);

  return trades;
}