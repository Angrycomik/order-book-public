package com.ab.shared.model;

import com.ab.shared.model.enums.OrderType;

import java.util.*;

public class OrderBook {
    private final List<OrderRecord> orders = Collections.synchronizedList(new ArrayList<>());

    public void add(OrderRecord incoming) {
        orders.add(incoming);
    }

    public boolean cancelOrder(Long orderId) {
        return orders.removeIf(o -> o.orderId().equals(orderId));
    }

    public List<OrderRecord> getOrders() {
        return orders;
    }

    public double getBestBuyPrice() {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.BUY)
                .mapToDouble(OrderRecord::price)
                .max()
                .orElse(0);
    }

    public Optional<OrderRecord> getBestBuyOrderRecord(OrderRecord incoming) {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.SELL && incoming.price() >= o.price())
                .min(Comparator.comparingDouble(OrderRecord::price));
    }

    public double getBestSellPrice() {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.SELL)
                .mapToDouble(OrderRecord::price)
                .min()
                .orElse(Double.MAX_VALUE);
    }

    public Optional<OrderRecord> getBestSellOrderRecord(OrderRecord incoming) {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.BUY && incoming.price() <= o.price())
                .max(Comparator.comparingDouble(OrderRecord::price));
    }

    public boolean hasMatchingOffer(OrderRecord incoming) {
        for (OrderRecord existing : orders) {
            if(isMatchingOffer(incoming, existing)){
                return true;
            }
        }
        return false;
    }

    public boolean isMatchingOffer(OrderRecord incoming, OrderRecord existing) {
        if (incoming.orderType().equals(existing.orderType())) {
            return false;
        }
        if(incoming.orderType().equals(OrderType.SELL)) {
            return existing.price() >= incoming.price();
        }
        return existing.price() <= incoming.price();
    }

    public TradeExecutionResult execute(OrderRecord incoming) {
        List<TradeRecord> trades = new ArrayList<>();

        while (incoming.quantity() > 0) {
            Optional<OrderRecord> matchOpt;

            // look for best match
            if (incoming.orderType() == OrderType.BUY) {
                matchOpt = getBestBuyOrderRecord(incoming);
            } else {
                matchOpt = getBestSellOrderRecord(incoming);
            }
            // no match - do nothing
            if (matchOpt.isEmpty()) {
                break;
            }

            OrderRecord match = matchOpt.get();
            int tradedAmount = Math.min(incoming.quantity(), match.quantity());

            trades.add(new TradeRecord(
                    incoming.instrument(),
                    match.price(),
                    tradedAmount,
                    incoming.userId(), incoming.orderId(),
                    match.userId(), match.orderId(),
                    incoming.orderType(),
                    System.currentTimeMillis()
            ));

            orders.remove(match);
            // if the order is fully filled - keep the rest
            if (match.quantity() > tradedAmount) {
                orders.add(new OrderRecord(
                        match.orderId(), match.userId(), match.instrument(), match.price(),
                        match.quantity() - tradedAmount, match.orderType()
                ));
            }

            incoming = new OrderRecord(incoming.orderId(), incoming.userId(), incoming.instrument(), incoming.price(),
                    incoming.quantity() - tradedAmount, incoming.orderType());
        }
        return new TradeExecutionResult(incoming, trades);
    }
}
