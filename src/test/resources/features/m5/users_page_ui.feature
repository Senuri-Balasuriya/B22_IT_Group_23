@ui @M5
Feature: Users page list, search and filter

  @M5-UI-01
  Scenario: M5-UI-01 Users list default view
    Given an active and an inactive UI client exist
    And the admin is on the Users page
    Then the default users list is correct

  @M5-UI-02
  Scenario: M5-UI-02 Search users
    Given an active UI client exists
    And the admin is on the Users page
    Then searching is partial and ignores case

  @M5-UI-03
  Scenario: M5-UI-03 Filter users by status
    Given an active and an inactive UI client exist
    And the admin is on the Users page
    Then the status filter shows the right users

  @M5-UI-04
  Scenario: M5-UI-04 No users found
    Given the admin is on the Users page
    When the admin searches users for "zzzzzz"
    Then the users message "No users found" is shown

  @M5-UI-05
  Scenario: M5-UI-05 Action button depends on status
    Given an active and an inactive UI client exist
    And the admin is on the Users page
    Then the action button matches each status

  @M5-UI-09
  Scenario: M5-UI-09 Admin cannot edit, reset or delete
    Given the admin is on the Users page
    Then the only row action is Activate or Deactivate
