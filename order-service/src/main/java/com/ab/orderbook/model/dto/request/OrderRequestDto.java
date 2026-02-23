package com.ab.orderbook.model.dto.request;

import com.ab.shared.model.enums.OrderType;

public record OrderRequestDto (
        String instrument,
        double price,
        int quantity,
        OrderType orderType
) {
}
