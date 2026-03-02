package com.ab.shared.model.dto;

import java.util.List;


public record OrderBookDto (String instrument, List<OrderRowDto> bids,  List<OrderRowDto> asks, long timestamp) {
}
