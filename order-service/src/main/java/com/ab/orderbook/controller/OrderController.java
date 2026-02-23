package com.ab.orderbook.controller;

import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.orderbook.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Void> createOrder(@RequestBody OrderRequestDto orderRequest, Authentication authentication) {
        orderService.createOrder(orderRequest, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
