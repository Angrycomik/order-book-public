package com.ab.orderservice.service;

import com.ab.orderservice.kafka.OrderPlacementProducer;
import com.ab.orderservice.model.Order;
import com.ab.orderservice.repository.OrderRepository;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.event.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service is responsible for cache recovery on startup
 */
@Service
public class OrderRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(OrderRecoveryService.class);

    private final OrderRepository orderRepository;
    private final OrderPlacementProducer orderPlacementProducer;

    public OrderRecoveryService(OrderRepository orderRepository, OrderPlacementProducer orderPlacementProducer) {
        this.orderRepository = orderRepository;
        this.orderPlacementProducer = orderPlacementProducer;
    }

    /**
     * Recovers cache for all existing instruments in the database
     */
    @EventListener(ApplicationReadyEvent.class)
    public void recoverActiveOrders() {
        log.info("Recovering active orders from database...");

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
