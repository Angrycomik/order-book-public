package com.ab.orderservice.service;

import com.ab.orderservice.exception.OrderNotFoundException;
import com.ab.orderservice.kafka.OrderPlacementProducer;
import com.ab.orderservice.model.Order;
import com.ab.orderservice.model.OrderBookUser;
import com.ab.orderservice.model.dto.response.ActiveOrderDto;
import com.ab.orderservice.model.dto.request.OrderRequestDto;
import com.ab.orderservice.repository.OrderRepository;
import com.ab.orderservice.service.interfaces.IOrderManagementService;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.response.OrderBookView;
import com.ab.shared.model.dto.event.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;
import java.util.Set;

/**
 * Service implementation for managing orders.
 * Handles order creation, cancellation, and retrieval of active orders.
 * Interacts with the database, Kafka for order placement events, and WebSocket service for broadcasting.
 */
@Service
public class OrderService implements IOrderManagementService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final int PAGE_SIZE = 10;

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final OrderPlacementProducer orderPlacementProducer;
    private final OrderBookBroadcastService broadcastService;

    public OrderService(OrderRepository orderRepository, UserService userService, OrderPlacementProducer orderPlacementProducer,
                        OrderBookBroadcastService broadcastService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.orderPlacementProducer = orderPlacementProducer;
        this.broadcastService = broadcastService;
    }

    /**
     * Retrieves a paginated list of active orders for a specific user.
     *
     * @param page     The  page index
     * @param username The username of the user requesting their active orders
     * @return A page of ActiveOrderDto containing the user's active orders
     */
    @Transactional(readOnly = true)
    public Page<ActiveOrderDto> getUserActiveOrders(int page, String username) {
        Long userId = userService.findByUsername(username).getId();

       Page<Order> orders = orderRepository.findByUserIdAndOrderStatusInOrderByIdDesc(
                userId,
                Set.of(OrderStatus.PENDING, OrderStatus.PARTIALLY_FILLED),
                PageRequest.of(page, PAGE_SIZE)
        );

       return orders.map(this::mapToDto);
    }

    private ActiveOrderDto mapToDto(Order order) {
        return new ActiveOrderDto(
                order.getId(),
                order.getInstrument(),
                order.getPrice(),
                order.getQuantity(),
                order.getOrderType(),
                order.getOrderStatus()
        );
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
            String sanitizedInstrument = instrument.replaceAll("[\n\r\t]", "_");
            log.info("No data in cache for {}", sanitizedInstrument);
        }
        return orderBookView;
    }

    @Transactional
    @Override
    public void cancelOrder(Long id, String username) {
        OrderBookUser user = userService.findByUsername(username);
        Order order = orderRepository.findById(id).orElseThrow(OrderNotFoundException::new);

        if (!order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not authorized to cancel this order");
        }

        if (order.getOrderStatus() == OrderStatus.PENDING || order.getOrderStatus() == OrderStatus.PARTIALLY_FILLED) {
            order.setOrderStatus(OrderStatus.CANCELED);
            orderRepository.save(order);

            OrderRecord orderRecord = new OrderRecord(
                    order.getId(),
                    user.getId(),
                    order.getInstrument(),
                    order.getPrice(),
                    order.getQuantity(),
                    order.getOrderType()
            );

            OrderEvent orderEvent = new OrderEvent(
                    "Order cancelled",
                    OrderStatus.CANCELED,
                    orderRecord
            );

            orderPlacementProducer.send(orderEvent);
        }
    }

    @Transactional
    public void updateOrder(OrderEvent event) {
        orderRepository.findById(event.getOrder().orderId()).ifPresent(order -> {
            order.setOrderStatus(event.getOrderStatus());
            order.setQuantity(event.getOrder().quantity());
            orderRepository.save(order);
        });
    }
}
