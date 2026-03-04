package com.ab.orderbook.service;

import com.ab.orderbook.kafka.OrderPlacementProducer;
import com.ab.orderbook.model.Order;
import com.ab.orderbook.model.OrderBookUser;
import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.orderbook.repository.OrderRepository;
import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.dto.OrderBookView;
import com.ab.shared.model.dto.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);
    OrderRepository orderRepository;
    UserService userService;
    OrderPlacementProducer orderPlacementProducer;
    OrderBookBroadcastService broadcastService;

    public OrderService(OrderRepository orderRepository, UserService userService, OrderPlacementProducer orderPlacementProducer,
                        OrderBookBroadcastService broadcastService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.orderPlacementProducer = orderPlacementProducer;
        this.broadcastService = broadcastService;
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

        orderPlacementProducer.send(orderEvent);
    }


    public OrderBookView getOrderBookView(String instrument) {
        OrderBookView orderBookView = broadcastService.getCache(instrument);

        if (orderBookView == null) {
            LOGGER.info("No data in cache for {}", instrument);        }

        return orderBookView;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void recoverActiveOrders() {
        List<Order> activeOrders = orderRepository.findAll().stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.PENDING || o.getOrderStatus() == OrderStatus.PARTIALLY_FILLED)
                .toList();

        for (Order o : activeOrders) {
            OrderEvent event = new OrderEvent(
                    "Load orders to memory",
                    o.getOrderStatus(),
                    new OrderRecord(o.getId(), o.getUser().getId(), o.getInstrument(), o.getPrice(), o.getQuantity(), o.getOrderType())
            );

            orderPlacementProducer.send(event);
        }
    }
}
