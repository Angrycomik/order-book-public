package com.ab.shared.model;

import com.ab.shared.model.enums.OrderType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Value;

@Value
public class Order {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String instrument;
    double price;
    int quantity;
    OrderType orderType;
}
