package com.ab.orderbook.service.interfaces;

import com.ab.orderbook.model.dto.request.OrderRequestDto;
import com.ab.shared.model.dto.OrderBookView;

/**
 * Interface for order management operations
 */
public interface IOrderManagementService {

    /**
     * Creates a new order for the specified user
     * 
     * @param orderRequest The order details
     * @param username The authenticated user's username
     */
    void createOrder(OrderRequestDto orderRequest, String username);

    /**
     * Retrieves the current order book view for an instrument
     * 
     * @param instrument Symbol (e.g. "AAA")
     * @return Aggregated order book view with bids and asks or null
     */
    OrderBookView getOrderBookView(String instrument);

}
