@api @M4 @new
Feature: New M4 test cases for reported bugs

  Background:
    Given the admin is logged in

  @M4-API-16 @BUG-M4-009
  Scenario: M4-API-16 Filtering by a leap day works
    When the admin sends GET "/api/admin/sales?soldFrom=2024-02-29&soldTo=2024-02-29"
    Then the status code is 200
