@api @M6
Feature: My purchases API (M6)

  Background:
    Given the admin is logged in

  @M6-API-13 @BUG-M6-015
  Scenario: M6-API-13 My Purchases shows only own purchases
    Given an M6 primary client with two purchases exists
    And another client "john_01" with a purchase exists
    When the client sends GET "/api/client/purchases"
    Then the status code is 200
    And only the M6 primary client's purchases are returned newest first
    And each M6 purchase has plant name, quantity, unit price, total price, and date
    And no M6 purchases belonging to the other client are returned
