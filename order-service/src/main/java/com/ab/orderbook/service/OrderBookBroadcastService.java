package com.ab.orderbook.service;

import com.ab.shared.model.dto.OrderBookView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderBookBroadcastService {
    private final Logger LOGGER = LoggerFactory.getLogger(OrderBookBroadcastService.class);
    private final Map<String, OrderBookView> cache = new ConcurrentHashMap<>();

    private final SimpMessagingTemplate messagingTemplate;

    public OrderBookBroadcastService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcast(OrderBookView orderBookView) {
        if (orderBookView == null || orderBookView.getInstrument() == null) {
            LOGGER.info("No view found");
            return;
        }

        cache.put(orderBookView.getInstrument(), orderBookView);

        String destination = "/topic/orderbook/" + orderBookView.getInstrument();
        LOGGER.info("Sending order book view to {}", destination);
        messagingTemplate.convertAndSend(destination, orderBookView);
    }

    public void updateCache(OrderBookView orderBookView) {
        if (orderBookView == null || orderBookView.getInstrument() == null) {
            return;
        }
        cache.put(orderBookView.getInstrument(), orderBookView);
    }

    public OrderBookView getCache(String instrument) {
        return cache.get(instrument);
    }
}
