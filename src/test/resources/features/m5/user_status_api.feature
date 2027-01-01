@api @M5
Feature: Admin activates and deactivates Client users (API)

  Background:
    Given the admin is logged in

  @M5-API-04
  Scenario: M5-API-04 Deactivate an active user
    And a new active client exists
    When the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    Then the status code is 200
    And the message is "User deactivated successfully."
    When the admin sends GET "/api/admin/users?search={client}"
    Then every listed user has status "INACTIVE"

  @M5-API-05
  Scenario: M5-API-05 Deactivate an inactive user
    And a new active client exists
    And the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    When the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    Then the status code is 409
    And the message is "User is already inactive"

  @M5-API-06
  Scenario: M5-API-06 Activate an inactive user
    And a new active client exists
    And the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    When the admin sends PATCH "/api/admin/users/{clientId}/activate"
    Then the status code is 200
    And the message is "User activated successfully."
    When the admin sends GET "/api/admin/users?search={client}"
    Then every listed user has status "ACTIVE"

  @M5-API-07
  Scenario: M5-API-07 Activate an active user
    And a new active client exists
    When the admin sends PATCH "/api/admin/users/{clientId}/activate"
    Then the status code is 409
    And the message is "User is already active"

  @M5-API-08
  Scenario: M5-API-08 Deactivate an Admin account
    When the admin sends PATCH "/api/admin/users/{adminId}/deactivate"
    Then the status code is 404
    And the message is "User not found"
    # the admin token still works, so the admin is still active
    When the admin sends GET "/api/admin/users"
    Then the status code is 200

  @M5-API-09
  Scenario: M5-API-09 Deactivate a missing user
    When the admin sends PATCH "/api/admin/users/99999/deactivate"
    Then the status code is 404
    And the message is "User not found"

  @M5-API-12
  Scenario: M5-API-12 Old token stays invalid after reactivation
    And a new active client exists
    And the client is logged in
    When the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    Then the status code is 200
    When the client sends GET "/api/client/purchases"
    Then the status code is 401
    And the message is "Your account is inactive. Please contact support."
    When the admin sends PATCH "/api/admin/users/{clientId}/activate"
    Then the status code is 200
    When the client sends GET "/api/client/purchases"
    Then the status code is 401

  @M5-API-13
  Scenario: M5-API-13 Inactive client can still browse
    And a new active client exists
    And the client is logged in
    And the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    When the client sends GET "/api/client/public/plants"
    Then the status code is 200
    When the guest sends GET "/api/client/public/plants"
    Then the status code is 200
