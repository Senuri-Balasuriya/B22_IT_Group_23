@api @M4
Feature: Admin sells a plant (API)

  Background:
    Given the admin is logged in

  @M4-API-01
  Scenario: M4-API-01 Create sale with valid quantity
    Given a sale plant "basil" has price 10.00 and stock 10
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{basil},"quantity":2}
    """
    Then the status code is 201
    And the message is "Sale completed successfully"
    And the sale total is "20.00" and the customer is "Admin"
    And the stock of "basil" is 8

  @M4-API-02
  Scenario: M4-API-02 Quantity greater than stock
    Given a sale plant "mint" has price 10.00 and stock 3
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{mint},"quantity":5}
    """
    Then the status code is 400 or 409
    And the response reports "Only 3 items available in stock"
    And the stock of "mint" is 3

  @M4-API-03
  Scenario: M4-API-03 Sell an out-of-stock plant
    Given a sale plant "lotus" has price 10.00 and stock 0
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{lotus},"quantity":1}
    """
    Then the status code is 409
    And the message is "This plant is out of stock"
    And the stock of "lotus" is 0

  @M4-API-04
  Scenario: M4-API-04 Quantity 0
    Given a sale plant "basil" has price 10.00 and stock 10
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{basil},"quantity":0}
    """
    Then the status code is 400
    And the field "quantity" has the error "Quantity must be greater than 0"

  @M4-API-05
  Scenario: M4-API-05 Decimal quantity
    Given a sale plant "basil" has price 10.00 and stock 10
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{basil},"quantity":1.5}
    """
    Then the status code is 400
    And the field "quantity" has the error "Quantity must be a whole number"

  @M4-API-06
  Scenario: M4-API-06 Sale without plant
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"quantity":1}
    """
    Then the status code is 400
    And the field "plantId" has the error "Plant is required"

  @M4-API-07
  Scenario: M4-API-07 Sale without quantity
    Given a sale plant "basil" has price 10.00 and stock 10
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":{basil}}
    """
    Then the status code is 400
    And the field "quantity" has the error "Quantity is required"

  @M4-API-08 @BUG-M4-007
  Scenario: M4-API-08 Sale for a missing plant
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":99999,"quantity":1}
    """
    Then the status code is 404
    And the message is "Plant not found"

  @M4-API-15
  Scenario: M4-API-15 Non-numeric plant ID
    When the admin sends POST "/api/admin/sales" with body:
    """
    {"plantId":"abc","quantity":1}
    """
    Then the status code is 400
    And the field "plantId" has the error "Plant must be a valid plant ID"
