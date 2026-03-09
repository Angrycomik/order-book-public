package com.ab.orderbook.controller;

import com.ab.orderbook.model.Trade;
import com.ab.orderbook.model.dto.response.TradeHistoryDto;
import com.ab.orderbook.service.TradeHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeHistoryController {
    private final TradeHistoryService tradeHistoryService;

    public TradeHistoryController(TradeHistoryService tradeHistoryService) {
        this.tradeHistoryService = tradeHistoryService;
    }

    @GetMapping("/{instrument}")
    public List<Trade> getTradeHistory(@PathVariable String instrument) {
        return tradeHistoryService.getRecentTrades(instrument);
    }

    @GetMapping("/history/{page}")
    public Page<TradeHistoryDto> getUserTradeHistory(Authentication authentication, @PathVariable int page) {
        return tradeHistoryService.getUserTradeHistory(authentication.getName(), page);
    }
}
