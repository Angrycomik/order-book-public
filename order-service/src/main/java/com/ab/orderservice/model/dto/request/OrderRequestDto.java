package com.ab.orderservice.model.dto.request;

import com.ab.shared.model.enums.OrderType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequestDto (
        @NotBlank(message = "Instrument is required")
        String instrument,

        @Positive(message = "Price must be positive")
        double price,

        @Min(value = 1, message = "Quantity must be at least 1")
        int quantity,

        @NotNull(message = "Order type is required")
        OrderType orderType
) {
}
