package com.ab.tradingengine.service.interfaces;

import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.response.OrderBookView;

/**
 * Interface for trade matching engine operations
 */
public interface ITradeMatchingEngine {

    /**
     * Executes a trade order through the matching engine
     * 
     * @param order The incoming order
     * @return The remaining order
     */
    OrderRecord executeTrade(OrderRecord order);

    /**
     * Builds an order book view for a specific instrument, aggregating bids and asks
     * 
     * @param instrument Symbol (e.g. "AAA")
     * @return Aggregated order book view with bids and asks
     */
    OrderBookView buildOrderBookView(String instrument);

    /**
     * Cancels an order in the order book
     *
     * @param order The order to cancel
     * @return true or false based on the operation success
     */
    boolean cancelOrder(OrderRecord order);

}
