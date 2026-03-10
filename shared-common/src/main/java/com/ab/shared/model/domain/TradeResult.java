package com.ab.shared.model.domain;

import java.util.List;

public record TradeResult(
        OrderRecord remainingOrder,
        List<TradeRecord> trades
) {}