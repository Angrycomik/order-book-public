package com.ab.tradingengine.service;

import com.ab.shared.model.OrderBook;
import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.enums.OrderType;
import com.ab.tradingengine.model.Exchange;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SORTService {
    private final Map<String, OrderBook> internalOrderBooks = new ConcurrentHashMap<>();
    private final List<Exchange> exchanges;

    public SORTService(List<Exchange> exchanges) {
        this.exchanges = exchanges;
    }

    public void executeTrade(OrderRecord order) {
        String instrument = order.instrument();
        OrderBook internal = internalOrderBooks.computeIfAbsent(instrument, k -> new OrderBook());

        double internalPrice = getBestPrice(order.orderType(), internal);
        BestPriceResult bestExternalPrice = findBestExternalPrice(instrument, order.orderType());

        if (shouldUseInternal(order.orderType(), internalPrice, bestExternalPrice.price())) {
            order = internal.execute(order);
        } else if (bestExternalPrice.exchange() != null && isGoodPrice(order.orderType(), order.price(), bestExternalPrice.price())) {
            order = bestExternalPrice.exchange().getOrderBook(instrument).execute(order);
        }

        if (order.quantity() > 0) {
            internal.add(order);
        }
    }

    private BestPriceResult findBestExternalPrice(String instrument, OrderType side) {
        Exchange bestExchange = null;
        double bestExternalPrice = side == OrderType.BUY ? Double.MAX_VALUE : 0;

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
            if (internalPrice == Double.MAX_VALUE){
                return false;
            }
            return internalPrice <= externalPrice;
        } else {
            if (internalPrice == 0) return false;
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
}
