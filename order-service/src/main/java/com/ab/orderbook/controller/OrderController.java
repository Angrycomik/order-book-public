package com.ab.orderbook.controller;

import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.orderbook.service.OrderService;
import com.ab.shared.model.dto.OrderBookView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Void> createOrder(@RequestBody OrderRequestDto orderRequest, Authentication authentication) {
        orderService.createOrder(orderRequest, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/orderbook/{instrument}")
    public ResponseEntity<OrderBookView> getOrderBook(@PathVariable String instrument) {
        OrderBookView orderBookView = orderService.getOrderBookView(instrument);
        if (orderBookView == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(orderBookView);
    }

}
