@ui @M6
Feature: Client catalog UI (M6)

  @M6-UI-01
  Scenario: M6-UI-01 Default Plant Catalog
    Given at least 13 plants exist for M6 catalog
    When a guest opens the M6 client catalog page
    Then exactly 12 plants are displayed on page 1 sorted by name ascending
    And each M6 catalog card shows name, category, 2-decimal price, stock badge, and Buy button
    And M6 catalog pagination is displayed

  @M6-UI-02 @BUG-M6-014
  Scenario: M6-UI-02 Stock badge rules
    Given M6 UI plants exist with stocks 0, 3, and 5
    When a guest opens the M6 client catalog page
    Then the M6 stock 0 plant shows a red "Out of Stock" badge with Buy disabled
    And the M6 stock 3 plant shows an orange "Only 3 left" badge with Buy enabled
    And the M6 stock 5 plant shows a green "In Stock" badge with Buy enabled

  @M6-UI-03
  Scenario: M6-UI-03 Search catalog and empty result
    Given an M6 aloe test plant exists
    When a guest opens the M6 client catalog page
    And the guest searches the M6 catalog for "ALOE"
    Then every displayed M6 catalog plant name contains "aloe" ignoring case
    When the guest searches the M6 catalog for "zzzzzz"
    Then the M6 catalog displays "No plants found"

  @M6-UI-04
  Scenario: M6-UI-04 Category filter structure and result
    Given an Indoor main category exists with plants in two subcategories
    When a guest opens the M6 client catalog page
    Then the M6 category filter shows main categories and subcategories
    When the guest filters the M6 catalog by category "Indoor"
    Then plants from all Indoor subcategories are displayed in the M6 catalog

  @M6-UI-05
  Scenario: M6-UI-05 Sort catalog by Price descending
    Given M6 UI plants exist with different prices
    When a guest opens the M6 client catalog page
    And the guest sorts the M6 catalog by Price descending
    Then displayed M6 catalog prices are ordered from highest to lowest

  @M6-UI-14
  Scenario: M6-UI-14 Guest clicks Buy on the catalog
    Given an M6 UI plant exists with stock 10 and price 10.00
    When a guest opens the M6 client catalog page
    And the guest clicks Buy on the available M6 plant
    Then the M6 browser is redirected to "/client/login"
    And the M6 Buy Plant page is not displayed
