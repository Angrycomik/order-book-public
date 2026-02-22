package com.ab.shared.model;

import com.ab.shared.model.enums.OrderType;

import java.util.List;

public class OrderBook {
    List<Order> orders;

    public void add(Order order) {
        orders.add(order);
    }

    public double getBestBuyPrice(Order order) {
        return orders.stream()
                .filter(o -> o.getOrderType() == OrderType.BUY)
                .mapToDouble(Order::getPrice)
                .max()
                .getAsDouble();
    }
}
