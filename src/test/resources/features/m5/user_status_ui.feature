@ui @M5
Feature: Activate and deactivate from the Users page

  @M5-UI-06 @BUG-M5-010
  Scenario: M5-UI-06 Deactivate prompt and cancel
    Given an active UI client exists
    And the admin is on the Users page
    When the admin clicks Deactivate for the client
    Then the deactivate prompt is shown
    When the admin cancels the prompt
    Then the client status is still "Active" after a reload

  @M5-UI-07
  Scenario: M5-UI-07 Deactivate a user
    Given an active UI client exists
    And the admin is on the Users page
    When the admin clicks Deactivate for the client
    Then the deactivate prompt is shown
    When the admin confirms the prompt
    Then the alert "User deactivated successfully." is shown
    And the client status is "Inactive"

  @M5-UI-08
  Scenario: M5-UI-08 Activate a user
    Given an inactive UI client exists
    And the admin is on the Users page
    When the admin clicks Activate for the client
    Then no confirmation prompt appears
    And the alert "User activated successfully." is shown
    And the client status is "Active"

  @M5-UI-10
  Scenario: M5-UI-10 Deactivated client is logged out
    Given an active UI client exists
    And the client is logged in on the Client App
    When the admin deactivates the client in the Admin App
    And the client opens My Purchases
    Then the client is sent to the login page with "Your account is inactive. Please contact support."

  @M5-UI-11
  Scenario: M5-UI-11 Purchase history after reactivation
    Given an active UI client exists
    And a UI test plant exists
    And the UI client has bought the plant
    And the client is logged in on the Client App
    When the admin deactivates the client in the Admin App
    Then the admin still sees the client's past sale
    When the admin reactivates the client in the Admin App
    Then the old client session is not restored
    And after a new login the purchase history is visible
