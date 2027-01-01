@api @M4
Feature: Search and filter sales (API)

  Background:
    Given the admin is logged in

  @M4-API-12
  Scenario: M4-API-12 Search sales by 'admin'
    Given a sale plant "basil" has price 10.00 and stock 10
    And the admin has sold 1 of "basil"
    And a client has bought 1 of "basil"
    When the admin sends GET "/api/admin/sales?search=admin&size=100"
    Then the status code is 200
    And every listed sale has customer "Admin"

  @M4-API-13
  Scenario: M4-API-13 From date after To date
    When the admin sends GET "/api/admin/sales?soldFrom=2026-11-20&soldTo=2026-11-19"
    Then the status code is 400
    And the message is "soldFrom must be on or before soldTo"

  @M4-API-14
  Scenario: M4-API-14 Filter by customer type Client
    Given a sale plant "basil" has price 10.00 and stock 10
    And the admin has sold 1 of "basil"
    And a client has bought 1 of "basil"
    When the admin sends GET "/api/admin/sales?customerType=CLIENT&search={basil.name}"
    Then the status code is 200
    And every listed sale has customer "{client}"
    When the admin sends GET "/api/admin/sales?search={basil.name}"
    Then 2 sales are listed
