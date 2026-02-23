package com.ab.orderbook.model;

import com.ab.shared.model.enums.OrderType;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "orders")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String instrument;
    private double price;
    private int quantity;
    private OrderType orderType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private OrderBookUser user;
}