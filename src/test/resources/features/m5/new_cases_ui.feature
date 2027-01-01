@ui @M5 @new
Feature: New M5 UI test cases for reported bugs

  @M5-UI-16 @BUG-M5-012
  Scenario: M5-UI-16 Admin and Client apps show the same time for one purchase
    Given an active UI client exists
    And a UI test plant exists
    And the UI client has bought the plant
    Then the purchase time is the same in Admin Sales and My Purchases
