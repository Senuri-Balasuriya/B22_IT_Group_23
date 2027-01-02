@api @M4
Feature: Sale price history and deleting sales (API)

  Background:
    Given the admin is logged in

  @M4-API-09
  Scenario: M4-API-09 Sale keeps the unit price at time of sale
    Given a sale plant "basil" has price 10.00 and stock 10
    And the admin has sold 2 of "basil"
    When the admin changes the price of "basil" to 15.00
    And the admin sends GET "/api/admin/sales?search={basil.name}"
    Then the status code is 200
    And the listed sale has total "20.00"

  @M4-API-10
  Scenario: M4-API-10 Deleting a sale restores stock
    Given a sale plant "basil" has price 10.00 and stock 10
    And the admin has sold 2 of "basil"
    When the admin sends DELETE "/api/admin/sales/{saleId}"
    Then the status code is 200
    And the message is "Sale deleted successfully"
    And the stock of "basil" is 10

  @M4-API-11
  Scenario: M4-API-11 Delete a missing sale
    When the admin sends DELETE "/api/admin/sales/99999"
    Then the status code is 404
    And the message is "Sale not found"
