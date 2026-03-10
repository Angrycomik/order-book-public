package com.ab.tradingengine.service;

import com.ab.shared.model.domain.OrderBook;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.domain.TradeResult;
import com.ab.shared.model.constant.SharedConstants;
import com.ab.shared.model.dto.response.OrderBookView;
import com.ab.shared.model.dto.response.PriceLevel;
import com.ab.shared.model.enums.OrderType;
import com.ab.tradingengine.kafka.TradeHistoryResultProducer;
import com.ab.tradingengine.model.Exchange;
import com.ab.tradingengine.service.interfaces.ITradeMatchingEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service implementation for Smart Order Routing (SORT) trading engine.
 * Routes orders to either the internal order book or connected external exchanges with the best available price.
 */
@Service
public class SORTService implements ITradeMatchingEngine {
    private static final Logger log = LoggerFactory.getLogger(SORTService.class);

    private final TradeHistoryResultProducer tradeHistoryResultProducer;

    private final Map<String, OrderBook> internalOrderBooks;
    private final List<Exchange> exchanges;


    public SORTService(List<Exchange> exchanges,
                       TradeHistoryResultProducer tradeHistoryResultProducer,
                       Map<String, OrderBook> internalOrderBooks
                       ) {
        this.exchanges = exchanges;
        this.tradeHistoryResultProducer = tradeHistoryResultProducer;
        this.internalOrderBooks = internalOrderBooks;
    }

    @Override
    public OrderRecord executeTrade(OrderRecord order) {
        String instrument = order.instrument();
        OrderBook internal = internalOrderBooks.computeIfAbsent(instrument, k -> new OrderBook());

        double bestInternalPrice = getBestPrice(order.orderType(), internal);
        BestPriceResult bestExternalPrice = findBestExternalPrice(instrument, order.orderType());

        log.info("Best price for instrument {} internal: {} external: {}", instrument, bestInternalPrice, bestExternalPrice);
        TradeResult result = new TradeResult(order, List.of());

        if (shouldUseInternal(order.orderType(), bestInternalPrice, bestExternalPrice.price())) {
            log.info("Using internal exchange");
            result = internal.execute(order);
        } else if (bestExternalPrice.exchange() != null && isGoodPrice(order.orderType(), order.price(), bestExternalPrice.price())) {
            log.info("Using external exchange: {}", bestExternalPrice.exchange().getName());
            result = bestExternalPrice.exchange().getOrderBook(instrument).execute(order);
        }

        result.trades().forEach(tradeHistoryResultProducer::send);
        order = result.remainingOrder();

        log.info("Trading cycle is finished. Order details: {}", order);

        if (order.quantity() > 0) {
            internal.add(order);
        }

        return  order;
    }

    /**
     * Finds the best price in the list of exchanges
     *
     * @param instrument Symbol (e.g. "AAA")
     * @param side The side of the book to check the price against
     * @return Best Price Result record with price and exchange reference
     */
    private BestPriceResult findBestExternalPrice(String instrument, OrderType side) {
        Exchange bestExchange = null;
        double bestExternalPrice = side == OrderType.BUY ? SharedConstants.NO_ASK_PRICE : SharedConstants.NO_BID_PRICE;

        for (Exchange exchange : exchanges) {
            OrderBook book = exchange.getOrderBook(instrument);
            double price = getBestPrice(side, book);

            if (side == OrderType.BUY) {
                if (price < bestExternalPrice) {
                    bestExternalPrice = price;
                    bestExchange = exchange;
                }
            } else {
                if (price > bestExternalPrice) {
                    bestExternalPrice = price;
                    bestExchange = exchange;
                }
            }
        }
        return new BestPriceResult(bestExchange, bestExternalPrice);
    }

    private boolean shouldUseInternal(OrderType side, double internalPrice, double externalPrice) {
        if (side == OrderType.BUY) {
            if (internalPrice == SharedConstants.NO_ASK_PRICE) {
                return false;
            }
            return internalPrice <= externalPrice;
        } else {
            if (internalPrice == SharedConstants.NO_BID_PRICE) {
                return false;
            }
            return internalPrice >= externalPrice;
        }
    }

    private boolean isGoodPrice(OrderType side, double userPrice, double marketPrice) {
        return side == OrderType.BUY ? marketPrice <= userPrice : marketPrice >= userPrice;
    }

    private double getBestPrice(OrderType side, OrderBook orderBook) {
        return side == OrderType.BUY ? orderBook.getBestSellPrice() : orderBook.getBestBuyPrice();
    }

    private record BestPriceResult(Exchange exchange, double price) {}

    @Override
    public boolean cancelOrder(OrderRecord order) {
        String instrument = order.instrument();
        OrderBook internal = internalOrderBooks.get(instrument);
        if (internal == null) {
            return false;
        }
        return internal.cancelOrder(order.orderId());
    }

    @Override
    public OrderBookView buildOrderBookView(String instrument) {
        OrderBook orderBook = internalOrderBooks.get(instrument);

        OrderBookView orderBookView = new OrderBookView();
        orderBookView.setInstrument(instrument);
        orderBookView.setTimestamp(System.currentTimeMillis());

        if (orderBook == null) {
            orderBookView.setBids(List.of());
            orderBookView.setAsks(List.of());
            return orderBookView;
        }

        List<PriceLevel> bids = aggregateOrders(orderBook, OrderType.BUY, true);
        List<PriceLevel> asks = aggregateOrders(orderBook, OrderType.SELL, false);

        orderBookView.setBids(bids);
        orderBookView.setAsks(asks);

        return orderBookView;
    }

    /**
     * Aggregates individual orders from an order book into groups by price
     *
     * @param orderBook The order book containing individual active orders
     * @param side      The side of the book to aggregate
     * @param desc      Sort by price descending (true) or ascending (false)
     * @return A list of order rows representing price groups and aggregated quantities
     */
    public List<PriceLevel> aggregateOrders(OrderBook orderBook, OrderType side, boolean desc) {
        Map<Double, Integer> ordersByPrice = new HashMap<>();

        for (OrderRecord order : orderBook.getOrders()) {
            if (order.orderType() == side) {
                ordersByPrice.merge(order.price(), order.quantity(), Integer::sum);
            }
        }

        return ordersByPrice.entrySet().stream()
                .map(e -> new PriceLevel(e.getKey(), e.getValue()))
                .sorted(desc
                        ? Comparator.comparingDouble(PriceLevel::price).reversed()
                        : Comparator.comparingDouble(PriceLevel::price))
                .toList();
    }
}
