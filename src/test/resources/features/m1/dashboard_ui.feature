@ui @M1
Feature: M1 Admin Dashboard UI

  @M1-UI-13
  Scenario: M1-UI-13 Dashboard summary and navigation
    Given plants with quantities zero four and five exist
    And the admin is logged in to the dashboard
    When the admin opens the dashboard
    Then the dashboard statistics match the category plant sales and users pages
    And dashboard UI low stock count increased by 2
    And dashboard revenue is shown with two decimal places
    And dashboard UI client counts exclude admins
    And the dashboard navigation item is highlighted

  @M1-UI-14
  Scenario: M1-UI-14 Dashboard updates after plant and sale
    Given the admin is logged in to the dashboard
    And the admin records dashboard values
    When the admin adds a plant with quantity 2
    And sells one unit of the plant
    And refreshes the dashboard
    Then total plants increased by 1
    And low stock count increased by 1
    And sales count increased by 1
    And revenue increased by the sale total

  @M1-UI-15
  Scenario: M1-UI-15 Dashboard client counts update after deactivation
    Given a controlled active client exists
    And the admin is logged in to the dashboard
    And the admin records client dashboard counts
    When the admin deactivates the controlled client
    And refreshes the dashboard
    Then active clients decreased by 1
    And inactive clients increased by 1
    And total clients remained unchanged
    And dashboard UI totals equal active plus inactive clients
    And dashboard UI client counts exclude admins
