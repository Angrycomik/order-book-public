package com.ab.tradingengine.kafka;

import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.response.OrderBookView;
import com.ab.shared.model.dto.event.OrderEvent;
import com.ab.shared.model.enums.OrderStatus;
import com.ab.tradingengine.service.SORTService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderPlacementConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacementConsumer.class);
    private final SORTService sortService;
    private final TradeReportProducer tradeReportProducer;
    private final OrderBookStateProducer orderBookStateProducer;

    public OrderPlacementConsumer(SORTService sortService, TradeReportProducer tradeReportProducer, OrderBookStateProducer orderBookStateProducer) {
        this.sortService = sortService;
        this.tradeReportProducer = tradeReportProducer;
        this.orderBookStateProducer = orderBookStateProducer;
    }

    @KafkaListener(topics = {"${spring.kafka.topic.order-placement}"}, groupId = "stock")
    public void consume(OrderEvent orderEvent) {
        log.info("Order Event received => {}", orderEvent);

        OrderRecord initialOrder = orderEvent.getOrder();

        if (orderEvent.getOrderStatus() == OrderStatus.CANCELED) {
            handleCancellation(orderEvent, initialOrder);
        } else {
            handleTradeExecution(orderEvent, initialOrder);
        }

        tradeReportProducer.sendResult(orderEvent);

        OrderBookView orderBookView = sortService.buildOrderBookView(initialOrder.instrument());
        orderBookStateProducer.send(orderBookView);
    }

    private void handleCancellation(OrderEvent orderEvent, OrderRecord initialOrder) {
        boolean result = sortService.cancelOrder(initialOrder);
        if (result) {
            orderEvent.setMessage("Order cancelled");
        } else {
            orderEvent.setMessage("Order not found or filled");
        }
    }

    private void handleTradeExecution(OrderEvent orderEvent, OrderRecord initialOrder) {
        OrderRecord processedOrder = sortService.executeTrade(initialOrder);
        orderEvent.setOrder(processedOrder);

        if (processedOrder.quantity() == 0) {
            orderEvent.setOrderStatus(OrderStatus.FILLED);
            orderEvent.setMessage("Trade fully executed");
        } else if (processedOrder.quantity() < initialOrder.quantity()) {
            orderEvent.setOrderStatus(OrderStatus.PARTIALLY_FILLED);
            orderEvent.setMessage("Trade partially executed");
        } else {
            orderEvent.setOrderStatus(OrderStatus.PENDING);
            orderEvent.setMessage("Added to order book");
        }
    }
}