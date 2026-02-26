package com.ab.tradingengine.service;

import com.ab.shared.model.OrderBook;
import com.ab.shared.model.OrderRecord;
import com.ab.shared.model.enums.OrderType;
import com.ab.tradingengine.kafka.OrderConsumer;
import com.ab.tradingengine.model.Exchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SORTService {
    private final Map<String, OrderBook> internalOrderBooks = new ConcurrentHashMap<>();
    private final List<Exchange> exchanges;
    private final Logger LOGGER = LoggerFactory.getLogger(SORTService.class);


    public SORTService(List<Exchange> exchanges) {
        this.exchanges = exchanges;
    }

    public void executeTrade(OrderRecord order) {
        String instrument = order.instrument();
        OrderBook internal = internalOrderBooks.computeIfAbsent(instrument, k -> new OrderBook());

        double bestInternalPrice = getBestPrice(order.orderType(), internal);
        BestPriceResult bestExternalPrice = findBestExternalPrice(instrument, order.orderType());

        LOGGER.info("Best price for instrument {} internal: {} external: {}", instrument, bestInternalPrice, bestExternalPrice);

        if (shouldUseInternal(order.orderType(), bestInternalPrice, bestExternalPrice.price())) {
            LOGGER.info("Using internal exchange");
            order = internal.execute(order);
        } else if (bestExternalPrice.exchange() != null && isGoodPrice(order.orderType(), order.price(), bestExternalPrice.price())) {
            LOGGER.info("Using external exchange: {}", bestExternalPrice.exchange().getName());
            order = bestExternalPrice.exchange().getOrderBook(instrument).execute(order);
        }

        LOGGER.info("Trading cycle is finished. Order details: {}", order);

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
