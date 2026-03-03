import { useState, useEffect } from "react";
import { orderbookApi } from "../services/api";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

export function useOrderBook(assetId) {
  const [asks, setAsks] = useState([]);
  const [bids, setBids] = useState([]);
  const [lastPrice, setLastPrice] = useState(0);

  useEffect(() => {
    setAsks([]);
    setBids([]);
    setLastPrice(0);

    let active = true;

    orderbookApi
      .fetchOrderbook(assetId)
      .then((data) => {
        if (!active) return;
        setAsks(data.asks || []);
        setBids(data.bids || []);
        setLastPrice(data.lastPrice || 0);
      })
      .catch((err) => console.error(err));

    const socket = new SockJS("http://localhost:8081/ws-orderbook");
    const client = new Client({
      webSocketFactory: () => socket,
      onConnect: () => {
        client.subscribe(`/topic/orderbook/${assetId}`, (message) => {
          const data = JSON.parse(message.body);
          if (!active) return;
          setAsks(data.asks || []);
          setBids(data.bids || []);
          setLastPrice(data.lastPrice || 0);
        });
      },
    });

    client.activate();
    return () => {
      active = false;
      client.deactivate();
    };
  }, [assetId]);

  return { asks, bids, lastPrice };
}
