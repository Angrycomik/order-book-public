package com.ab.shared.model;

import com.ab.shared.model.domain.OrderBook;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.enums.OrderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderBookTest {

    private OrderBook book;

    @BeforeEach
    void setUp() {
        book = new OrderBook();
    }

    @Test
    void givenExistingSellOrders_whenCreatingBuyRequest_thenRequestIsFullyFilledWithLowestPriceFirst() {
        // Create requests: from user with ids 1 and 2, different price and quantity
        book.add(new OrderRecord(1L, 1L, "AAA", 10.0, 100, OrderType.SELL));
        book.add(new OrderRecord(2L, 2L, "AAA", 11.0, 50, OrderType.SELL));

        // New buy request for a price of 11 with quantity 120
        OrderRecord incoming = new OrderRecord(3L, 3L, "AAA", 11.0, 120, OrderType.BUY);
        OrderRecord remaining = book.execute(incoming).remainingOrder();

        assertEquals(0, remaining.quantity(), "Incoming request should be fully filled");
        // After trade - only trade with higher price (11) is left
        assertEquals(1, book.getOrders().size());
        OrderRecord rest = book.getOrders().getFirst();
        assertEquals(11.0, rest.price());
        assertEquals(30, rest.quantity());
        assertEquals(OrderType.SELL, rest.orderType());
    }

    @Test
    void givenExistingBuyOrders_whenCreatingSellRequest_thenRequestIsFullyFilledWithHighestPriceFirst() {
        // Create requests: from user with ids 1 and 2, different price and quantity
        book.add(new OrderRecord(4L, 1L, "AAA", 11.0, 100, OrderType.BUY));
        book.add(new OrderRecord(5L, 2L, "AAA", 10.0, 50, OrderType.BUY));

        // New buy request for a price of 11 with quantity 120
        OrderRecord incoming = new OrderRecord(6L, 3L, "AAA", 9.0, 120, OrderType.SELL);
        OrderRecord remaining = book.execute(incoming).remainingOrder();

        assertEquals(0, remaining.quantity());
        assertEquals(1, book.getOrders().size());
        // After trade - only trade with lower price (10) is left
        OrderRecord rest = book.getOrders().getFirst();
        assertEquals(10, rest.price());
        assertEquals(30, rest.quantity());
        assertEquals(OrderType.BUY, rest.orderType());
    }

    @Test
    void noMatchLeavesIncomingUnchanged_andBookUntouched() {
        book.add(new OrderRecord(7L, 1L, "AAA", 10.0, 100, OrderType.SELL));

        // Buy request is expecting price cheaper than the current offer
        OrderRecord incoming = new OrderRecord(8L, 2L, "AAA", 9.0, 50, OrderType.BUY);
        OrderRecord remaining = book.execute(incoming).remainingOrder(); // no match - should return the same object since it's not fulfilled

        assertEquals(incoming, remaining);
        assertEquals(1, book.getOrders().size());
    }

    @Test
    void hasMatchingOfferCorrectness() {
        book.add(new OrderRecord(9L, 1L, "AAA", 10.0, 100, OrderType.SELL));
        book.add(new OrderRecord(10L, 2L, "AAA", 9.0, 100, OrderType.BUY));

        assertTrue(book.hasMatchingOffer(new OrderRecord(11L, 3L, "AAA", 10.0, 10, OrderType.BUY)));
        assertTrue(book.hasMatchingOffer(new OrderRecord(12L, 3L, "AAA", 9.0, 10, OrderType.SELL)));
        assertFalse(book.hasMatchingOffer(new OrderRecord(13L, 3L, "AAA", 8.9, 10, OrderType.BUY)));
        assertFalse(book.hasMatchingOffer(new OrderRecord(14L, 3L, "AAA", 10.1, 10, OrderType.SELL)));
    }
}
