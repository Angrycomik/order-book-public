package com.ab.shared.model;

import java.util.List;

public record TradeExecutionResult(
        OrderRecord remainingOrder,
        List<TradeRecord> trades
) {}