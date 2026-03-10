package com.ab.orderservice.model.dto.response;

import com.ab.shared.model.enums.OrderStatus;
import com.ab.shared.model.enums.OrderType;

public record ActiveOrderDto(
        Long orderId,
        String instrument,
        double price,
        int quantity,
        OrderType type,
        OrderStatus status
) {}

