package com.ab.orderservice.service;

import com.ab.orderservice.model.OrderBookUser;
import com.ab.orderservice.model.Trade;
import com.ab.orderservice.model.dto.response.TradeHistoryDto;
import com.ab.orderservice.repository.OrderRepository;
import com.ab.orderservice.repository.TradeRepository;
import com.ab.shared.model.domain.TradeRecord;
import com.ab.shared.model.enums.OrderType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeHistoryServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private TradeRepository tradeRepository;
    @Mock
    private UserService userService;

    @InjectMocks
    private TradeHistoryService tradeHistoryService;

    private Trade createTrade(Long takerId, Long makerId, OrderType takerSide) {
        return Trade.builder()
                .id(1L)
                .instrument("AAA")
                .price(100)
                .quantity(10)
                .takerSide(takerSide)
                .timestamp(System.currentTimeMillis())
                .takerUserId(takerId)
                .makerUserId(makerId)
                .build();
    }

    @Test
    void givenTradeRecord_whenProcessAndSaveTrade_thenSaveTrade() {
        TradeRecord record = new TradeRecord("AAA", 100.0, 10, 1L, 10L, 2L, 20L, OrderType.BUY, System.currentTimeMillis());

        when(tradeRepository.save(any(Trade.class))).thenAnswer(i -> {
            Trade trade = i.getArgument(0);
            trade.setId(1L);
            return trade;
        });

        Trade result = tradeHistoryService.processAndSaveTrade(record);

        assertThat(result.getInstrument()).isEqualTo(record.instrument());
        assertThat(result.getPrice()).isEqualTo(record.price());
        assertThat(result.getQuantity()).isEqualTo(record.quantity());
        assertThat(result.getTakerSide()).isEqualTo(record.takerSide());
        assertThat(result.getTimestamp()).isEqualTo(record.timestamp());
        assertThat(result.getTakerUserId()).isEqualTo(record.takerUserId());
        assertThat(result.getMakerUserId()).isEqualTo(record.makerUserId());

        verify(tradeRepository).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1, 2, BUY, BUY",   // User=1, Taker=1, Maker=2, TakerSide=BUY ExpectedSide=BUY
            "2, 1, 2, BUY, SELL",  // User=2, Taker=1, Maker=2, TakerSide=BUY ExpectedSide=SELL
            "2, 1, 2, SELL, BUY"   // User=2, Taker=1, Maker=2, TakerSide=SELL ExpectedSide=BUY
    })
    void whenGetUserTradeHistory_thenSideIsCalculatedCorrectly(Long userId, Long takerId, Long makerId, OrderType takerSide, OrderType expectedSide) {
        String username = "user" + userId;
        OrderBookUser user = new OrderBookUser();
        user.setId(userId);

        when(userService.findByUsername(username)).thenReturn(user);

        Trade trade = createTrade(takerId, makerId, takerSide);

        when(tradeRepository.findByTakerUserIdOrMakerUserIdOrderByTimestampDesc(eq(userId), eq(userId), any()))
                .thenReturn(new PageImpl<>(List.of(trade)));

        Page<TradeHistoryDto> result = tradeHistoryService.getUserTradeHistory(0, username);

        assertThat(result.getContent()).hasSize(1);
        TradeHistoryDto dto = result.getContent().getFirst();

        assertThat(dto.instrument()).isEqualTo("AAA");
        assertThat(dto.price()).isEqualTo(100.0);
        assertThat(dto.quantity()).isEqualTo(10);
        assertThat(dto.side()).isEqualTo(expectedSide);
    }
}
