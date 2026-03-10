package com.ab.orderservice.repository;

import com.ab.orderservice.model.Trade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findTop25ByInstrumentOrderByTimestampDesc(String instrument);

    Page<Trade> findByTakerUserIdOrMakerUserIdOrderByTimestampDesc(Long takerUserId, Long makerUserId, Pageable pageable);
}