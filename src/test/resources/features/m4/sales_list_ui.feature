@ui @M4
Feature: Admin Sales list (UI)

  @M4-UI-01
  Scenario: M4-UI-01 Sales list default view
    Given admin and client sales exist
    When the admin opens the Sales page
    Then the default sales list is correct

  @M4-UI-02
  Scenario: M4-UI-02 Search by customer 'admin'
    Given admin and client sales exist
    When the admin opens the Sales page
    And the admin searches sales for "admin"
    Then only sales by "Admin" are listed

  @M4-UI-03
  Scenario: M4-UI-03 Filter by customer type
    Given admin and client sales exist
    When the admin opens the Sales page
    Then the customer type filter defaults to "All"
    And filtering the test plant sales by customer type works

  @M4-UI-04
  Scenario: M4-UI-04 Filter by sold date range
    Given admin and client sales exist
    When the admin opens the Sales page
    Then filtering by today shows the test sales and filtering by yesterday does not

  @M4-UI-05
  Scenario: M4-UI-05 From date after To date
    When the admin opens the Sales page
    And the admin filters sales from "2026-11-20" to "2026-11-19"
    # The page words this differently from the API (see README)
    Then the date error '"Sold to" must be on or after "Sold from"' is shown

  @M4-UI-06
  Scenario: M4-UI-06 No sales found
    When the admin opens the Sales page
    And the admin searches sales for "zzzzzz"
    Then the sales message "No sales found" is shown

  @M4-UI-15
  Scenario: M4-UI-15 Sort by Total price and Quantity
    Given sales with different totals and quantities exist
    When the admin opens the Sales page
    Then sorting by Total price ascending and Quantity descending works
