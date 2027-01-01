@M3 @M3-UI
Feature: M3 Plant Management UI

  Background:
    Given Admin is logged in to the Admin App UI

  @M3-UI-01
  Scenario: M3-UI-01 Plant list default view
    Given At least two plants exist with different prices via API
    When Admin navigates to the Plants page
    Then Plant table should show columns "Name", "Category", "Price", "Quantity", "Actions"
    And The "Add Plant" button should be visible
    And Prices should be formatted to 2 decimal places, names sorted ascending, and each row should have Edit and Delete

  @M3-UI-02 @BUG-M3-01
  Scenario: M3-UI-02 Low stock badge shown only for quantity below 5
    Given Plants exist with quantity 4 and quantity 5 via API
    When Admin navigates to the Plants page
    Then Quantity 4 plant should show the "Low" badge
    And Quantity 5 plant should not show the "Low" badge

  @M3-UI-03
  Scenario: M3-UI-03 Search plant by partial name
    Given A plant containing "Aloe" exists via API
    When Admin navigates to the Plants page
    And Admin searches for "ALOE"
    Then All displayed plant names should contain "aloe"

  @M3-UI-04
  Scenario: M3-UI-04 Filter by main category
    Given At least two plants exist with different prices via API
    When Admin navigates to the Plants page
    And Admin selects category filter containing "Indoor"
    Then Plant table should display plants under "Indoor"

  @M3-UI-05
  Scenario: M3-UI-05 Sort plants by Price
    Given At least two plants exist with different prices via API
    When Admin navigates to the Plants page
    And Admin clicks the "Price" column header
    Then Prices should be sorted ascending
    When Admin clicks the "Price" column header
    Then Prices should be sorted descending

  @M3-UI-06
  Scenario: M3-UI-06 No plants found message
    When Admin navigates to the Plants page
    And Admin searches for "zzzzzz"
    Then Page should display "No plants found"

  @M3-UI-07
  Scenario: M3-UI-07 Add a valid plant
    When Admin opens the Add Plant page
    And Admin submits plant form with unique name "UiPlant", category "Cactus", price "12.5", quantity "10"
    Then Page should redirect to "/admin/plants" with message "Plant created successfully"
    And The last created UI plant should show price "12.50"

  @M3-UI-08
  Scenario: M3-UI-08 Add plant with all fields empty
    When Admin opens the Add Plant page
    And Admin clicks Save on the plant form
    Then Form should display errors "Plant name is required", "Category is required", "Price is required", "Quantity is required"

  @M3-UI-09 @M3-UI-10 @M3-UI-11
  Scenario Outline: <testId> Add plant field validation
    When Admin opens the Add Plant page
    And Admin submits plant form with name "<name>", category "Cactus", price "<price>", quantity "<qty>"
    Then Form should display validation message "<expectedError>"

    Examples:
      | testId   | name       | price    | qty | expectedError                                  |
      | M3-UI-09 | ab         | 10       | 5   | Plant name must be between 3 and 25 characters |
      | M3-UI-10 | Rare Plant | 10000.01 | 5   | Price cannot exceed 10000.00                   |
      | M3-UI-11 | Neg Qty    | 10       | -1  | Quantity cannot be negative                    |

  @M3-UI-12
  Scenario: M3-UI-12 Category dropdown lists sub-categories only
    When Admin opens the Add Plant page
    Then Category dropdown should allow selecting "Cactus" and not main category "Indoor"

  @M3-UI-13
  Scenario: M3-UI-13 Edit a non-existing plant
    When Admin opens URL "/admin/plants/edit/99999"
    Then Page should display "Plant not found"

  @M3-UI-14
  Scenario: M3-UI-14 Delete a plant without sales
    When Admin opens the Add Plant page
    And Admin submits plant form with unique name "TempDel", category "Cactus", price "15", quantity "6"
    And Admin deletes the last created UI plant and confirms
    Then Page should display "Plant deleted successfully"
    And The last created UI plant should no longer appear in the list

  @M3-UI-15
  Scenario: M3-UI-15 Delete a plant that has sales records
    Given A plant with a sale exists via API for UI delete test
    When Admin navigates to the Plants page
    And Admin deletes the sold plant and confirms
    Then Page should display "Plant cannot be deleted because it has sales records."
    And The sold plant should still remain in the list