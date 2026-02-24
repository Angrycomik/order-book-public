package com.ab.tradingengine.model;

import com.ab.shared.model.OrderBook;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Exchange {
    private String name;
    private Map<String, OrderBook> orderBooks = new HashMap<>();
    private double currentDaysTotalTradedValue = 0;
    private double feeLadder = 0;

    public OrderBook getOrderBook(String instrument) {
        return orderBooks.computeIfAbsent(instrument, k -> new OrderBook());
    }
}