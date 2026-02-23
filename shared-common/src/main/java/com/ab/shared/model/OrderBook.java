package com.ab.shared.model;

import com.ab.shared.model.enums.OrderType;

import java.util.List;

public class OrderBook {
    List<OrderRecord> orderRecords;

    public void add(OrderRecord orderRecord) {
        orderRecords.add(orderRecord);
    }

    public double getBestBuyPrice(OrderRecord orderRecord) {
        return orderRecords.stream()
                .filter(o -> o.orderType() == OrderType.BUY)
                .mapToDouble(OrderRecord::price)
                .max()
                .getAsDouble();
    }
}
