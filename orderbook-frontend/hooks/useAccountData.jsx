import { useState, useEffect } from "react";
import { orderbookApi } from "@/services/api";

export default function useAccountData(user) {
  const [activeOrders, setActiveOrders] = useState([]);
  const [ordersPage, setOrdersPage] = useState(0);
  const [ordersTotalPages, setOrdersTotalPages] = useState(0);

  const [tradeHistory, setTradeHistory] = useState([]);
  const [historyPage, setHistoryPage] = useState(0);
  const [historyTotalPages, setHistoryTotalPages] = useState(0);

  useEffect(() => {
    if (!user) return;

    orderbookApi
      .fetchActiveOrders(ordersPage)
      .then((data) => {
        setActiveOrders(data.content || []);
        setOrdersTotalPages(data.totalPages || 0);
      })
      .catch((err) => console.error(err));
  }, [user, ordersPage]);

  useEffect(() => {
    if (!user) return;

    orderbookApi
      .fetchUserTradeHistory(historyPage)
      .then((data) => {
        setTradeHistory(data.content || []);
        setHistoryTotalPages(data.totalPages || 0);
      })
      .catch((err) => console.error(err));
  }, [user, historyPage]);

  return {
    activeOrders,
    setActiveOrders,
    ordersPage,
    setOrdersPage,
    ordersTotalPages,
    tradeHistory,
    historyPage,
    setHistoryPage,
    historyTotalPages,
  };
}
