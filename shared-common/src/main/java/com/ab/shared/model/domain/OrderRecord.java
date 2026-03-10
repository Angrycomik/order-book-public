package com.ab.shared.model.domain;

import com.ab.shared.model.enums.OrderType;

public record OrderRecord(Long orderId, Long userId, String instrument, double price, int quantity, OrderType orderType) {
}
