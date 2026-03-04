Feature: Trading Engine Matching Logic
  As a trading engine
  I want to match buy and sell orders internally or using exchanges
  To provide best execution price for users

  Background:
    Given the internal order book for "AAA" is empty

  Scenario: Fully match internal buy and sell order
    Given internal "SELL" order for "AAA" at 150.0 for 10 units
    When "BUY" order for "AAA" at 150.0 for 10 units is added
    Then the order should be fully filled
    And the "AAA" order book should have 0 sell and 0 buy orders

  Scenario: Match a single buy order with multiple smaller sell orders
    Given internal "SELL" order for "AAA" at 150.0 for 5 units
    And internal "SELL" order for "AAA" at 150.0 for 5 units
    When "BUY" order for "AAA" at 150.0 for 10 units is added
    Then the order should be fully filled
    And the "AAA" order book should have 0 sell and 0 buy orders

  Scenario: Route to external exchange when it offers a better price
    Given external exchange "XTB" with "AAA" for a "SELL" price of 145.0
    And internal "SELL" order for "AAA" at 150.0 for 10 units
    When "BUY" order for "AAA" at 150.0 for 10 units is added
    Then the trade should be executed on the "XTB" exchange
    And internal "SELL" order at 150.0 should exist in the order book

  Scenario: View order book grouped by price
    Given internal "BUY" order for "AAA" at 150.0 for 10 units
    And internal "BUY" order for "AAA" at 150.0 for 5 units
    And internal "SELL" order for "AAA" at 151.0 for 20 units
    Then the grouped order book for "AAA" should be:
      | side | price | quantity |
      | BUY  | 150.0 | 15       |
      | SELL | 151.0 | 20       |