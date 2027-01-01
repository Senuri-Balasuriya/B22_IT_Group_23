@api @M6
Feature: Buy plant API (M6)

  Background:
    Given the admin is logged in
    And a new active client exists
    And the client is logged in

  @M6-API-08
  Scenario: M6-API-08 Buy info shows exact available stock
    Given an M6 plant exists with stock 10 and price 10.00
    When the client sends GET "/api/client/plants/{m6PlantId}/buy-info"
    Then the status code is 200
    And the M6 buy info shows plant name, unit price 10.00, and available stock 10

  @M6-API-09
  Scenario: M6-API-09 Purchase with valid quantity
    Given an M6 plant exists with stock 10 and price 10.00
    When the client sends POST "/api/client/purchases" with body:
      """
      {"plantId":{m6PlantId},"quantity":2}
      """
    Then the status code is 201
    And the M6 purchase total price is 20.00
    And the M6 plant stock via Admin API is 8
    When the admin sends GET "/api/admin/sales?search={m6PlantName}&size=100"
    Then the status code is 200
    And admin sales lists the M6 purchase for the client username

  @M6-API-10
  Scenario: M6-API-10 Purchase quantity above available stock
    Given an M6 plant exists with stock 3 and price 10.00
    When the client sends POST "/api/client/purchases" with body:
      """
      {"plantId":{m6PlantId},"quantity":5}
      """
    Then the status code is 400 or 409
    And the response reports "Only 3 items available in stock"
    And the M6 plant stock via Admin API is 3

  @M6-API-11
  Scenario: M6-API-11 Purchase of an out-of-stock plant
    Given an M6 plant exists with stock 0 and price 10.00
    When the client sends POST "/api/client/purchases" with body:
      """
      {"plantId":{m6PlantId},"quantity":1}
      """
    Then the status code is 409
    And the message is "This plant is out of stock"

  @M6-API-12
  Scenario: M6-API-12 Purchase with quantity 0
    Given an M6 plant exists with stock 10 and price 10.00
    When the client sends POST "/api/client/purchases" with body:
      """
      {"plantId":{m6PlantId},"quantity":0}
      """
    Then the status code is 400
    And the field "quantity" has the error "Quantity must be greater than 0"
