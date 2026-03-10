package com.ab.orderservice.model;

import com.ab.shared.model.enums.OrderType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "trades")
public class Trade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String instrument;
    private double price;
    private int quantity;
    private OrderType takerSide;
    private long timestamp;

    private Long takerUserId;
    private Long makerUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taker_order_id")
    private Order takerOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maker_order_id")
    private Order makerOrder;
}