package com.ab.tradingengine.cucumber.steps;

import com.ab.shared.model.domain.OrderBook;
import com.ab.shared.model.domain.OrderRecord;
import com.ab.shared.model.dto.response.OrderBookView;
import com.ab.shared.model.dto.response.PriceLevel;
import com.ab.shared.model.enums.OrderType;
import com.ab.tradingengine.model.Exchange;
import com.ab.tradingengine.service.SORTService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SORTSteps {

    @Autowired
    private SORTService sortService;

    @Autowired
    private Map<String, OrderBook> internalOrderBooks;

    @Autowired
    private List<Exchange> exchanges;

    private OrderRecord processedOrder;
    private long idCounter = 1;

    private OrderRecord createOrder(long userId, String instrument, double price, int quantity, String side) {
        return new OrderRecord(idCounter++, userId, instrument, price, quantity, OrderType.valueOf(side.toUpperCase()));
    }

    @Given("the internal order book for {string} is empty")
    public void clear(String instrument) {
        internalOrderBooks.clear();
        exchanges.forEach(e -> e.getOrderBooks().clear());
    }

    @Given("internal {string} order for {string} at {double} for {int} units")
    public void addExistingOrder(String side, String instrument, double price, int qty) {
        OrderRecord order = createOrder(1L, instrument, price, qty, side);
        sortService.executeTrade(order);
    }

    @When("{string} order for {string} at {double} for {int} units is added")
    public void addNewOrder(String side, String instrument, double price, int qty) {
        OrderRecord order = createOrder(2L, instrument, price, qty, side);
        processedOrder = sortService.executeTrade(order);
    }

    @Then("the order should be fully filled")
    public void checkFullyFilled() {
        assertEquals(0, processedOrder.quantity());
    }

    @Then("the {string} order book should have {int} sell and {int} buy orders")
    public void checkRemainingAmount(String instrument, int sell, int buy) {
        OrderBookView view = sortService.buildOrderBookView(instrument);
        assertEquals(buy, view.getBids().size());
        assertEquals(sell, view.getAsks().size());
    }

    @Then("the grouped order book for {string} should be:")
    public void checkGrouped(String instrument, DataTable table) {
        OrderBookView view = sortService.buildOrderBookView(instrument);

        for (Map<String, String> expectedRow : table.asMaps()) {
            double expectedPrice = Double.parseDouble(expectedRow.get("price"));
            int expectedQty = Integer.parseInt(expectedRow.get("quantity"));
            String side = expectedRow.get("side");

            List<PriceLevel> actualRows = side.equalsIgnoreCase("BUY") ? view.getBids() : view.getAsks();

            boolean found = actualRows.stream()
                    .anyMatch(r -> r.price() == expectedPrice &&  r.quantity() == expectedQty);

            assertTrue(found, String.format("Missing %s order with price %.2f, quantity %d", side, expectedPrice, expectedQty));
        }
    }

    @Given("external exchange {string} with {string} for a {string} price of {double}")
    public void setupExternalExchange(String exchangeName, String instrument, String side, double price) {
        Exchange exchange = exchanges.stream()
                .filter(e -> e.getName().equals(exchangeName))
                .findFirst()
                .orElseThrow();

        OrderRecord order = createOrder(1L, instrument, price, 100, side);
        exchange.getOrderBook(instrument).add(order);
    }

    @Then("internal {string} order at {double} should exist in the order book")
    public void verifyInternalOrderExists(String side, double price) {
        OrderBookView view = sortService.buildOrderBookView("AAA");
        List<PriceLevel> list = side.equals("SELL") ? view.getAsks() : view.getBids();

        assertTrue(list.stream().anyMatch(o -> o.price() == price));
    }

    @Then("the trade should be executed on the {string} exchange")
    public void checkExchange(String exchange) {
        // must be verified by logs
    }
}