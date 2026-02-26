package com.ab.orderbook.service;

import com.ab.orderbook.kafka.OrderProducer;
import com.ab.orderbook.model.Order;
import com.ab.orderbook.model.OrderBookUser;
import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.orderbook.repository.OrderRepository;
import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.dto.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    OrderRepository orderRepository;
    UserService userService;
    OrderProducer orderProducer;

    public OrderService(OrderRepository orderRepository, UserService userService, OrderProducer orderProducer) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.orderProducer = orderProducer;
    }

    @Transactional
    public void createOrder(OrderRequestDto orderRequest, String username) {
        OrderBookUser user = userService.findByUsername(username);

        Order order = Order.builder()
                .user(user)
                .instrument(orderRequest.instrument())
                .price(orderRequest.price())
                .quantity(orderRequest.quantity())
                .orderType(orderRequest.orderType())
                .orderStatus(OrderStatus.PENDING)
                .build();

        orderRepository.save(order);

        OrderRecord orderRecord = new OrderRecord(
                order.getId(),
                user.getId(),
                order.getInstrument(),
                order.getPrice(),
                order.getQuantity(),
                order.getOrderType()
        );

        OrderEvent orderEvent = new OrderEvent();
        orderEvent.setMessage("New order placed");
        orderEvent.setOrderStatus(OrderStatus.PENDING);
        orderEvent.setOrder(orderRecord);

        orderProducer.sendMessage(orderEvent);
    }
}
