package com.ab.shared.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderBookView {
    private String instrument;
    private List<OrderRowDto> bids;
    private List<OrderRowDto> asks;
    private long timestamp;
}
