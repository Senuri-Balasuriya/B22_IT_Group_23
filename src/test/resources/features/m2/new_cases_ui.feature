@ui @M2 @new
Feature: New M2 UI test cases for reported bugs

  @M2-UI-16 @BUG-M2-003
  Scenario: M2-UI-16 Reset clears the category search input after refreshing the list
    Given an unused M2 UI category exists
    And the admin is on the M2 Categories page
    When the admin searches for the unused M2 category
    And the admin sorts M2 categories by Name
    And the admin clicks Reset on the M2 Categories page
    Then the M2 category search input is empty

  @M2-UI-17 @BUG-M2-004
  Scenario: M2-UI-17 Deleted main category is removed from the Parent filter dropdown
    Given an unused M2 UI category exists
    And the admin is on the M2 Categories page
    When the admin deletes M2 category "Herbs"
    And the admin confirms the M2 delete prompt
    Then the M2 page displays "Category deleted successfully"
    When the admin clears the M2 search input and clicks Search without Reset
    Then the deleted M2 category is not in the Parent filter dropdown
