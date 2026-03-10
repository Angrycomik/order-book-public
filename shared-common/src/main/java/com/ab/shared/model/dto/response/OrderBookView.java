package com.ab.shared.model.dto.response;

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
    private List<PriceLevel> bids;
    private List<PriceLevel> asks;
    private long timestamp;
}
