@api @M5
Feature: Public plant details (API)

  Background:
    Given the admin is logged in

  @M5-API-14
  Scenario: M5-API-14 Plant details show the category path
    And a plant exists in a new sub-category
    When the guest sends GET "/api/client/public/plants/{plantId}"
    Then the status code is 200
    And the plant details are correct

  @M5-API-15
  Scenario: M5-API-15 Unknown plant
    When the guest sends GET "/api/client/public/plants/99999"
    Then the status code is 404
    And the message is "Plant not found"
