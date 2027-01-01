@ui @M6
Feature: Buy plant UI (M6)

  @M6-UI-06
  Scenario: M6-UI-06 Buy Plant page content and total
    Given an M6 UI client is logged in
    And an M6 UI plant exists with stock 10 and price 10.00
    When the client opens the M6 Buy Plant page for that plant
    Then the M6 Buy Plant page shows plant name, unit price "10.00", and available stock 10
    And the M6 quantity input defaults to 1 and total price is "10.00"
    When the client changes the M6 buy quantity to 3
    Then the displayed M6 total price updates to "30.00"
    When the client clicks Cancel on the M6 Buy Plant page
    Then the browser returns to the M6 Plant Details page

  @M6-UI-07
  Scenario: M6-UI-07 Successful purchase
    Given an M6 UI client is logged in
    And an M6 UI plant exists with stock 10 and price 10.00
    When the client opens the M6 Buy Plant page for that plant
    And the client enters M6 quantity 2 and clicks Confirm Purchase
    Then the M6 browser is redirected to "/client/purchases"
    And the M6 page alert "Purchase completed successfully." is displayed
    And the purchased M6 plant is listed in My Purchases
    And the M6 plant stock via Admin API is 8

  @M6-UI-08
  Scenario: M6-UI-08 Buy page for an out-of-stock plant
    Given an M6 UI client is logged in
    And an M6 UI plant exists with stock 0 and price 10.00
    When the client opens the M6 Buy Plant page for that plant
    Then the M6 Buy Plant page displays "This plant is out of stock"
    And the M6 Confirm Purchase button is disabled

  @M6-UI-09
  Scenario: M6-UI-09 Quantity above available stock
    Given an M6 UI client is logged in
    And an M6 UI plant exists with stock 3 and price 10.00
    When the client opens the M6 Buy Plant page for that plant
    And the client enters M6 quantity 5 and clicks Confirm Purchase
    Then the M6 Buy Plant page stays open and displays "Only 3 items available in stock"
    And the M6 plant stock via Admin API is 3

  @M6-UI-10
  Scenario: M6-UI-10 Quantity 0 on Buy page
    Given an M6 UI client is logged in
    And an M6 UI plant exists with stock 10 and price 10.00
    When the client opens the M6 Buy Plant page for that plant
    And the client enters M6 quantity 0 and clicks Confirm Purchase
    Then the M6 Buy Plant page displays "Quantity must be greater than 0"
    And the M6 plant stock via Admin API is 10

  @M6-UI-11
  Scenario: M6-UI-11 Buy page for unknown plant
    Given an M6 UI client is logged in
    When the client opens M6 path "/client/plants/99999/buy"
    Then the M6 Buy Plant page displays "Plant not found"
