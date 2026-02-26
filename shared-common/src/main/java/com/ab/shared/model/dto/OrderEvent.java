package com.ab.shared.model.dto;

import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderEvent {
    private String message;
    private OrderStatus orderStatus;
    private OrderRecord order;
}