@ui @M4
Feature: Delete sales and cross-app purchases (UI)

  @M4-UI-12
  Scenario: M4-UI-12 Delete a sale
    Given a UI sale plant with stock 10 exists
    And the admin has sold 2 of the UI plant
    When the admin deletes that sale on the Sales page
    Then the sales alert "Sale deleted successfully" is shown
    And the sale is removed from Admin Sales
    And the stock is now 10

  @M4-UI-13 @BUG-M4-008
  Scenario: M4-UI-13 Client purchase appears in Admin Sales
    Given a UI sale plant with stock 10 exists
    When a UI client buys 1 of the plant in the Client App
    Then Admin Sales lists that purchase with total "10.00"
    And the stock is now 9

  @M4-UI-14
  Scenario: M4-UI-14 Deleting a Client purchase removes it from My Purchases
    Given a UI sale plant with stock 10 exists
    When a UI client buys 1 of the plant in the Client App
    And the admin deletes that sale on the Sales page
    Then the sales alert "Sale deleted successfully" is shown
    And the sale is removed from Admin Sales
    And the purchase is gone from My Purchases
    # The sheet expects an increase by the sold quantity, not a fixed number
    And the stock went up by 1 when the sale was deleted
