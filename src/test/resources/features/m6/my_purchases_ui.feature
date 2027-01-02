@ui @M6
Feature: My purchases UI (M6)

  @M6-UI-12 @BUG-M6-015
  Scenario: M6-UI-12 My Purchases list
    Given an M6 UI primary client with two purchases exists
    And another M6 UI client with a purchase exists
    And the M6 UI primary client logs in
    When the client navigates to M6 My Purchases
    Then only the M6 UI primary client's purchases are listed newest first
    And each M6 purchase row shows plant name, quantity, unit price at purchase time, total price, and date
    And no edit or cancel option is available on M6 My Purchases

  @M6-UI-13 @BUG-M6-015
  Scenario: M6-UI-13 My Purchases with no purchases
    Given an M6 UI client is logged in
    When the client navigates to M6 My Purchases
    Then M6 My Purchases displays "You have not made any purchases yet."

  @M6-UI-15
  Scenario: M6-UI-15 Guest opens My Purchases directly
    When a guest navigates directly to M6 path "/client/purchases"
    Then the M6 browser is redirected to "/client/login"
