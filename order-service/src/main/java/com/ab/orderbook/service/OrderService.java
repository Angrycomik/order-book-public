package com.ab.orderbook.service;

import com.ab.orderbook.kafka.OrderPlacementProducer;
import com.ab.orderbook.model.Order;
import com.ab.orderbook.model.OrderBookUser;
import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.orderbook.repository.OrderRepository;
import com.ab.orderbook.service.interfaces.IOrderManagementService;
import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.dto.OrderBookView;
import com.ab.shared.model.dto.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService implements IOrderManagementService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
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
    @Override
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

    @Override
    public OrderBookView getOrderBookView(String instrument) {
        OrderBookView orderBookView = broadcastService.getCache(instrument);

        if (orderBookView == null) {
            log.info("No data in cache for {}", instrument);        }

        return orderBookView;
    }
}
