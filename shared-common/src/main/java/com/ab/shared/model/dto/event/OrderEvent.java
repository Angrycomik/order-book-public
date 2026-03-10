package com.ab.shared.model.dto.event;

import com.ab.shared.model.domain.OrderRecord;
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