package com.ab.orderservice.service.interfaces;

import com.ab.orderservice.model.dto.request.OrderRequestDto;
import com.ab.orderservice.model.dto.response.ActiveOrderDto;
import com.ab.shared.model.dto.response.OrderBookView;
import org.springframework.data.domain.Page;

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

    /**
     * Retrieves active orders for a user
     *
     * @param page Page number
     * @param username The authenticated user's username
     * @return Page object of active orders
     */
    Page<ActiveOrderDto> getUserActiveOrders(int page, String username);

    /**
     * Cancels the existing order
     *
     * @param id The order to cancel
     * @param username The authenticated user's username
     */
    void cancelOrder(Long id, String username);
}
