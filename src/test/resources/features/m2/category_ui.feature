@ui @M2
Feature: M2 category management UI

  @M2-UI-01
  Scenario: M2-UI-01 Category list default view
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    Then the M2 Category list layout is shown

  @M2-UI-02
  Scenario: M2-UI-02 Search category by partial name
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin searches M2 categories with the partial mixed-case fixture
    Then M2 category "Search" is shown

  @M2-UI-03
  Scenario: M2-UI-03 Filter category by parent
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin filters M2 categories by parent "main"
    Then M2 category "Cactus" is shown
    And all M2 filtered categories have the selected parent

  @M2-UI-04
  Scenario: M2-UI-04 Sort categories by Parent
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin sorts M2 categories by Parent
    Then M2 category parents are sorted ascending
    When the admin sorts M2 categories by Parent again
    Then M2 category parents are sorted descending

  @M2-UI-05
  Scenario: M2-UI-05 No category found
    Given the admin is on the M2 Categories page
    When the admin searches M2 categories for "zzzzzz"
    Then the M2 page displays "No category found"

  @M2-UI-06
  Scenario: M2-UI-06 Add main category
    Given the admin is on the M2 Categories page
    When the admin opens the M2 Add Category page
    And the admin submits M2 category name "unique:Main" under parent "none"
    Then the M2 page displays "Category created successfully"

  @M2-UI-07
  Scenario: M2-UI-07 Add sub-category
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin opens the M2 Add Category page
    And the admin submits M2 category name "unique:Sub" under parent "main"
    Then the M2 page displays "Category created successfully"

  @M2-UI-08
  Scenario: M2-UI-08 Empty category name
    Given the admin is on the M2 Categories page
    When the admin opens the M2 Add Category page
    And the admin submits M2 category name "" under parent "none"
    Then the M2 category form displays "Category name is required"

  @M2-UI-09
  Scenario: M2-UI-09 Add category with too-short name
    Given the admin is on the M2 Categories page
    When the admin opens the M2 Add Category page
    And the admin submits M2 category name "ab" under parent "none"
    Then the M2 category form displays "Category name must be between 3 and 10 characters"

  @M2-UI-10
  Scenario: M2-UI-10 Add duplicate category name
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin opens the M2 Add Category page
    And the admin submits M2 category name "INDOOR" under parent "none"
    Then the M2 category form displays "Category name already exists"

  @M2-UI-11
  Scenario: M2-UI-11 Parent dropdown has no edited category or sub-category
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin opens M2 edit page for the main category
    Then the M2 parent dropdown contains only the allowed main categories

  @M2-UI-12
  Scenario: M2-UI-12 Edit unknown category
    Given the admin is on the M2 Categories page
    When the admin opens M2 category edit URL 99999
    Then the M2 page displays "Category not found"
    And the M2 page displays "Back to Categories"

  @M2-UI-13
  Scenario: M2-UI-13 Delete unused category
    Given an unused M2 UI category exists
    And the admin is on the M2 Categories page
    When the admin deletes M2 category "Herbs"
    And the admin confirms the M2 delete prompt
    Then the M2 page displays "Category deleted successfully"
    And the M2 category no longer exists

  @M2-UI-14
  Scenario: M2-UI-14 Delete category with sub-category
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin deletes M2 category "Indoor"
    And the admin confirms the M2 delete prompt
    Then the category delete message reports 2 sub-categories

  @M2-UI-15
  Scenario: M2-UI-15 Move category with sub-category under another category
    Given M2 UI main and sub-categories exist
    And the admin is on the M2 Categories page
    When the admin moves M2 main category under another main category
    Then the M2 category form displays "A category with sub-categories cannot be moved under another category"
