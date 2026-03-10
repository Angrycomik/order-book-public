package com.ab.orderservice.service;

import com.ab.shared.model.dto.response.OrderBookView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for broadcasting order book updates to connected clients
 * via WebSocket and maintaining a local cache of the latest order book state.
 */
@Service
public class OrderBookBroadcastService {
    private static final Logger log = LoggerFactory.getLogger(OrderBookBroadcastService.class);

    private final Map<String, OrderBookView> cache = new ConcurrentHashMap<>();

    private final SimpMessagingTemplate messagingTemplate;

    public OrderBookBroadcastService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Broadcasts the given order book view to subscribers of the specific instrument
     *
     * @param orderBookView the current view of the order book to broadcast
     */
    public void broadcast(OrderBookView orderBookView) {
        if (orderBookView == null || orderBookView.getInstrument() == null) {
            log.info("No view found");
            return;
        }

        cache.put(orderBookView.getInstrument(), orderBookView);

        String destination = "/topic/orderbook/" + orderBookView.getInstrument();
        log.info("Sending order book view to {}", destination);
        messagingTemplate.convertAndSend(destination, orderBookView);
    }

    /**
     * Updates the local cache with the given order book view without broadcasting
     *
     * @param orderBookView the order book view to cache
     */
    public void updateCache(OrderBookView orderBookView) {
        if (orderBookView == null || orderBookView.getInstrument() == null) {
            return;
        }
        cache.put(orderBookView.getInstrument(), orderBookView);
    }

    /**
     * Retrieves the cache for a specific instrument
     *
     * @param instrument instrument identifier (e.g. "AAA")
     * @return the cached OrderBookView
     */
    public OrderBookView getCache(String instrument) {
        return cache.get(instrument);
    }
}
