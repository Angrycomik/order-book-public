package com.ab.orderbook.service;

import com.ab.orderbook.model.Trade;
import com.ab.orderbook.repository.OrderRepository;
import com.ab.orderbook.repository.TradeRepository;
import com.ab.shared.model.TradeRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TradeHistoryService {
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;

    public TradeHistoryService(OrderRepository orderRepository, TradeRepository tradeRepository) {
        this.orderRepository = orderRepository;
        this.tradeRepository = tradeRepository;
    }

    @Transactional
    public Trade processAndSaveTrade(TradeRecord tradeRecord) {
        Trade trade = new Trade();
        trade.setInstrument(tradeRecord.instrument());
        trade.setPrice(tradeRecord.price());
        trade.setQuantity(tradeRecord.quantity());
        trade.setTakerSide(tradeRecord.takerSide());
        trade.setTimestamp(tradeRecord.timestamp());
        trade.setTakerUserId(tradeRecord.takerUserId());
        trade.setMakerUserId(tradeRecord.makerUserId());

        orderRepository.findById(tradeRecord.takerOrderId()).ifPresent(trade::setTakerOrder);
        orderRepository.findById(tradeRecord.makerOrderId()).ifPresent(trade::setMakerOrder);

        return tradeRepository.save(trade);
    }

    public List<Trade> getRecentTrades(String instrument) {
        return tradeRepository.findTop25ByInstrumentOrderByTimestampDesc(instrument);
    }
}
