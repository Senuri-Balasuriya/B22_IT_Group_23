@ui @M1 @new
Feature: New M1 UI test cases for reported bugs

  @M1-UI-16 @BUG-M1-001
  Scenario: M1-UI-16 Admin App top bar spells QA Training App correctly on every page
    Given the admin is logged in to the dashboard
    Then the Admin App top bar reads "QA Training App · Admin" on all admin pages
