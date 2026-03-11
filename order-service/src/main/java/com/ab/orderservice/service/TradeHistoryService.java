package com.ab.orderservice.service;

import com.ab.orderservice.model.Trade;
import com.ab.orderservice.model.OrderBookUser;
import com.ab.orderservice.model.dto.response.TradeHistoryDto;
import com.ab.orderservice.repository.OrderRepository;
import com.ab.orderservice.repository.TradeRepository;
import com.ab.orderservice.service.interfaces.ITradeHistoryManagementService;
import com.ab.shared.model.domain.TradeRecord;
import com.ab.shared.model.enums.OrderStatus;
import com.ab.shared.model.enums.OrderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TradeHistoryService implements ITradeHistoryManagementService {
    private static final Logger log = LoggerFactory.getLogger(TradeHistoryService.class);

    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final UserService userService;

    private static final int PAGE_SIZE = 10;

    public TradeHistoryService(OrderRepository orderRepository, TradeRepository tradeRepository, UserService userService) {
        this.orderRepository = orderRepository;
        this.tradeRepository = tradeRepository;
        this.userService = userService;
    }

    @Transactional
    @Override
    public Trade processAndSaveTrade(TradeRecord tradeRecord) {
        log.info("Saving trade record {}", tradeRecord);

        Trade trade = Trade.builder()
                .instrument(tradeRecord.instrument())
                .price(tradeRecord.price())
                .quantity(tradeRecord.quantity())
                .takerSide(tradeRecord.takerSide())
                .timestamp(tradeRecord.timestamp())
                .takerUserId(tradeRecord.takerUserId())
                .makerUserId(tradeRecord.makerUserId())
                .build();

        orderRepository.findById(tradeRecord.takerOrderId()).ifPresent(trade::setTakerOrder);
        orderRepository.findById(tradeRecord.makerOrderId()).ifPresent(makerOrder -> {
            int newQty = makerOrder.getQuantity() - tradeRecord.quantity();
            makerOrder.setQuantity(Math.max(0, newQty));
            makerOrder.setOrderStatus(newQty <= 0 ? OrderStatus.FILLED : OrderStatus.PARTIALLY_FILLED);
            orderRepository.save(makerOrder);
        });

        return tradeRepository.save(trade);
    }

    @Override
    public List<Trade> getRecentTrades(String instrument) {
        return tradeRepository.findTop25ByInstrumentOrderByTimestampDesc(instrument);
    }

    @Override
    public Page<TradeHistoryDto> getUserTradeHistory(int page, String username) {
        log.info("Getting trade history for user {}", username);

        OrderBookUser user = userService.findByUsername(username);
        Page<Trade> trades = tradeRepository.findByTakerUserIdOrMakerUserIdOrderByTimestampDesc(
                user.getId(), user.getId(), PageRequest.of(page, PAGE_SIZE));

        return trades.map(t -> mapToDto(t, user.getId()));
    }

    private TradeHistoryDto mapToDto(Trade trade, Long userId) {
        OrderType side;
        if (trade.getTakerUserId().equals(userId)) {
            side = trade.getTakerSide();
        } else {
            side = trade.getTakerSide() == OrderType.BUY
                    ? OrderType.SELL
                    : OrderType.BUY;
        }

        return new TradeHistoryDto(
                trade.getId(),
                trade.getInstrument(),
                trade.getPrice(),
                trade.getQuantity(),
                side,
                trade.getTimestamp()
        );
    }
}
