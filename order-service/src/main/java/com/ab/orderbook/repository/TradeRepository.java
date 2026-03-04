package com.ab.orderbook.repository;

import com.ab.orderbook.model.Trade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findTop25ByInstrumentOrderByTimestampDesc(String instrument);
}