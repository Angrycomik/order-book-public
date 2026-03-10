package com.ab.orderservice.model.dto.response;

import com.ab.shared.model.enums.OrderType;

public record TradeHistoryDto(
        Long tradeId,
        String instrument,
        double price,
        int quantity,
        OrderType side,
        long timestamp
) {}

