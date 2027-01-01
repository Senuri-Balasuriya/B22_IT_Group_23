@ui @M5
Feature: Registration, plant details and header in the Client App

  @M5-UI-12
  Scenario: M5-UI-12 New registration appears in Users list
    When a guest registers a new account in the Client App
    Then the new client is listed as Active with today's date

  @M5-UI-13
  Scenario: M5-UI-13 Plant details page
    Given a UI test plant exists
    When a guest opens the plant from the catalog
    Then the plant details page is correct
    And Back to Catalog returns to the catalog

  @M5-UI-14
  Scenario: M5-UI-14 Unknown plant
    When a guest opens an unknown plant
    Then "Plant not found" is displayed

  @M5-UI-15
  Scenario: M5-UI-15 Header links and /client redirect
    Given an active UI client exists
    Then a guest at /client sees the catalog with Login and Register
    And a logged-in client sees username, My Purchases and Logout
