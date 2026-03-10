package com.ab.orderbook.service.interfaces;

import com.ab.orderbook.model.Trade;
import com.ab.orderbook.model.dto.response.TradeHistoryDto;
import com.ab.shared.model.TradeRecord;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Interface for trade history management operations
 */
public interface ITradeHistoryManagementService {

    /**
     * Creates object with the trade information and saves it
     *
     * @param tradeRecord Trade to be saved
     * @return Saved object
     */
    Trade processAndSaveTrade(TradeRecord tradeRecord);

    /**
     * Retrieves the list of last completed trades for an instrument
     *
     * @param instrument Symbol (e.g. "AAA")
     * @return List of recent trades
     */
    List<Trade> getRecentTrades(String instrument);

    /**
     * Retrieves trade history for a user
     *
     * @param page Page number
     * @param username The authenticated user's username
     * @return Page object of completed trades
     */
    Page<TradeHistoryDto> getUserTradeHistory(int page, String username);


}
