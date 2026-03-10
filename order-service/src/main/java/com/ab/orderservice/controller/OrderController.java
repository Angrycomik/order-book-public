package com.ab.orderservice.controller;

import com.ab.orderservice.model.dto.response.ActiveOrderDto;
import com.ab.orderservice.model.dto.request.OrderRequestDto;
import com.ab.orderservice.service.OrderService;
import com.ab.shared.model.dto.response.OrderBookView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Order", description = "Endpoints for managing active orders")
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Create a new order", description = "Places a new order for a specific instrument")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order request"),
    })
    @PostMapping
    public ResponseEntity<Void> createOrder(@RequestBody @Valid OrderRequestDto orderRequest, Authentication authentication) {
        orderService.createOrder(orderRequest, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @Operation(summary = "Get order book", description = "Retrieves the current order book for a given instrument")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order book retrieved successfully"),
            @ApiResponse(responseCode = "204", description = "No order book found for the instrument")
    })
    @GetMapping("/orderbook/{instrument}")
    public ResponseEntity<OrderBookView> getOrderBook(
            @Parameter(description = "Financial instrument identifier (e.g. AAA)", required = true)
            @PathVariable @NotBlank String instrument) {
        OrderBookView orderBookView = orderService.getOrderBookView(instrument);
        if (orderBookView == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(orderBookView);
    }

    @Operation(summary = "Get active orders for a user", description = "Retrieves a paginated list of active orders for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of active orders retrieved successfully"),
    })
    @GetMapping("/active/{page}")
    public Page<ActiveOrderDto> getActiveOrderBook(
            @Parameter(description = "Page number for pagination (0-based)", required = true)
            @PathVariable @Min(0) int page, Authentication authentication) {
        return orderService.getUserActiveOrders(page, authentication.getName());
    }

    @Operation(summary = "Cancel an order", description = "Cancels an active order by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "403", description = "Order not owned by user"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(
            @Parameter(description = "ID of the order to cancel", required = true)
            @PathVariable @Positive Long id, Authentication authentication) {
        orderService.cancelOrder(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
