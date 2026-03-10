package com.ab.orderservice.controller;

import com.ab.orderservice.model.Trade;
import com.ab.orderservice.model.dto.response.TradeHistoryDto;
import com.ab.orderservice.service.TradeHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Order", description = "Endpoints for managing trade history")
@RequestMapping("/api/trades")
@Validated
public class TradeHistoryController {
    private final TradeHistoryService tradeHistoryService;

    public TradeHistoryController(TradeHistoryService tradeHistoryService) {
        this.tradeHistoryService = tradeHistoryService;
    }

    @Operation(summary = "Get latest trade history for instrument", description = "Retrieves latest trades for a specific instrument across all users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Last trades retrieved successfully"),
    })
    @GetMapping("/{instrument}")
    public List<Trade> getTradeHistory(@PathVariable @NotBlank String instrument) {
        return tradeHistoryService.getRecentTrades(instrument);
    }

    @Operation(summary = "Get latest trade history for a user", description = "Retrieves latest trades for a specific instrument for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Last trades retrieved successfully"),
    })
    @GetMapping("/history/{page}")
    public Page<TradeHistoryDto> getUserTradeHistory(
            @Parameter(description = "Page number", required = true)
            @PathVariable @Min(0) int page,
            Authentication authentication) {
        return tradeHistoryService.getUserTradeHistory(page, authentication.getName());
    }
}
