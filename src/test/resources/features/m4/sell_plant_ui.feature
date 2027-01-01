@ui @M4
Feature: Admin Sell Plant page (UI)

  @M4-UI-07
  Scenario: M4-UI-07 Plant dropdown content
    Given UI sale plants with stock 10, 3 and 0 exist
    When the admin opens the Sell Plant page
    Then the dropdown lists only the plants in stock, in name order

  @M4-UI-08
  Scenario: M4-UI-08 Sell a plant successfully
    Given a UI sale plant with stock 10 exists
    When the admin opens the Sell Plant page
    And the admin sells "2" of the plant
    Then the sales alert "Sale completed successfully" is shown
    And the new sale has customer "Admin" and the stock is 8

  @M4-UI-09
  Scenario: M4-UI-09 Quantity above stock
    Given a UI sale plant with stock 3 exists
    When the admin opens the Sell Plant page
    And the admin sells "5" of the plant
    Then the quantity error "Only 3 items available in stock" is shown
    And the stock is still 3

  @M4-UI-10
  Scenario: M4-UI-10 Quantity 0
    Given a UI sale plant with stock 10 exists
    When the admin opens the Sell Plant page
    And the admin sells "0" of the plant
    Then the quantity error "Quantity must be greater than 0" is shown

  @M4-UI-11
  Scenario: M4-UI-11 Submit without a plant
    When the admin opens the Sell Plant page
    And the admin submits quantity "1" without a plant
    Then the plant error "Plant is required" is shown
