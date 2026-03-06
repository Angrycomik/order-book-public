import { useEffect, useState } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

export function useStompClient(user) {
  const [client, setClient] = useState(null);

  useEffect(() => {
    if (!user) {
      setClient(null);
      return;
    }

    const url = `${process.env.NEXT_PUBLIC_API_URL}/ws-orderbook`

    const socket = new SockJS(url);
    const stompClient = new Client({
      webSocketFactory: () => socket,
      onConnect: () => setClient(stompClient),
    });

    stompClient.activate();
    return () => stompClient.deactivate();
  }, [user]);

  return client;
}
