package com.ab.shared.model.domain;

import com.ab.shared.model.enums.OrderType;

public record TradeRecord(
        String instrument,
        double price,
        int quantity,
        Long takerUserId,
        Long takerOrderId,
        Long makerUserId,
        Long makerOrderId,
        OrderType takerSide,
        long timestamp
) {}