package com.ab.shared.model;

import com.ab.shared.model.enums.OrderType;
import lombok.Getter;

import java.util.*;

/**
 * Represents the order book for a specific instrument.
 * Contains the list of active orders and provides methods for order matching and execution.
 * This class handles the core logic for matching buy and sell orders.
 */
@Getter
public class OrderBook {
    private static final double NO_BID_PRICE = 0;
    private static final double NO_ASK_PRICE = Double.MAX_VALUE;

    private final List<OrderRecord> orders = Collections.synchronizedList(new ArrayList<>());

    /**
     * Adds a new order record to the order book
     *
     * @param incoming the order to add
     */
    public void add(OrderRecord incoming) {
        orders.add(incoming);
    }

    /**
     * Cancels an order by its id
     *
     * @param orderId ID of the order to cancel
     * @return true or false
     */
    public boolean cancelOrder(Long orderId) {
        return orders.removeIf(o -> o.orderId().equals(orderId));
    }

    /**
     * Retrieves highest buy price in the order book
     *
     * @return the highest buy price, or 0 if no buy orders exist
     */
    public double getBestBuyPrice() {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.BUY)
                .mapToDouble(OrderRecord::price)
                .max()
                .orElse(NO_BID_PRICE);
    }

    /**
     * Retrieves the lowest sell price in the order book
     *
     * @return the lowest sell price, or Double.MAX_VALUE if no sell orders exist
     */
    public double getBestSellPrice() {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.SELL)
                .mapToDouble(OrderRecord::price)
                .min()
                .orElse(NO_ASK_PRICE);
    }

    /**
     * Finds the best matching SELL order for an incoming BUY order
     *
     * @param incoming the incoming BUY order
     * @return an Optional with the best matching SELL order
     */
    public Optional<OrderRecord> getBestBuyOrderRecord(OrderRecord incoming) {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.SELL && incoming.price() >= o.price())
                .min(Comparator.comparingDouble(OrderRecord::price));
    }

    /**
     * Finds the best matching BUY order for an incoming SELL order
     *
     * @param incoming the incoming SELL order
     * @return an Optional with the best matching BUY order
     */
    public Optional<OrderRecord> getBestSellOrderRecord(OrderRecord incoming) {
        return orders.stream()
                .filter(o -> o.orderType() == OrderType.BUY && incoming.price() <= o.price())
                .max(Comparator.comparingDouble(OrderRecord::price));
    }

    /**
     * Checks if there is any existing order that matches the incoming order
     *
     * @param incoming the incoming order to find a match for
     * @return true if a matching order exists, false otherwise
     */
    public boolean hasMatchingOffer(OrderRecord incoming) {
        for (OrderRecord existing : orders) {
            if(isMatchingOffer(incoming, existing)){
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if an incoming order matches an existing order
     *
     * @param incoming the incoming order
     * @param existing the existing order
     * @return true if the orders match, false otherwise
     */
    public boolean isMatchingOffer(OrderRecord incoming, OrderRecord existing) {
        if (incoming.orderType().equals(existing.orderType())) {
            return false;
        }
        if(incoming.orderType().equals(OrderType.SELL)) {
            return existing.price() >= incoming.price();
        }
        return existing.price() <= incoming.price();
    }

    /**
     * Core execution logic.
     * Matches the incoming order with the existing orders to generate trades.
     * Updates the order book by removing filled orders and adding any remaining quantity of the incoming order.
     *
     * @param incoming the incoming order
     * @return a TradeExecutionResult with the updated incoming order and generated trades
     */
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
