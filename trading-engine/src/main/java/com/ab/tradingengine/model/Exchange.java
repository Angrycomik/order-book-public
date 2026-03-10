package com.ab.tradingengine.model;

import com.ab.shared.model.domain.OrderBook;
import lombok.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class Exchange {
    private String name;
    private Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();
    private double currentDaysTotalTradedValue = 0;
    private double feeLadder = 0;

    public Exchange(String name) {
        this.name = name;
    }

    public OrderBook getOrderBook(String instrument) {
        return orderBooks.computeIfAbsent(instrument, k -> new OrderBook());
    }
}