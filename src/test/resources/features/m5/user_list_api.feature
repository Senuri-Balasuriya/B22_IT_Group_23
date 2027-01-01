@api @M5
Feature: Admin views, searches and filters Client users (API)

  Background:
    Given the admin is logged in

  @M5-API-01
  Scenario: M5-API-01 List shows Client accounts only
    When the admin sends GET "/api/admin/users?search=user@qatraining.local"
    Then the status code is 200
    And the user list includes "user"
    When the admin sends GET "/api/admin/users?search=admin@qatraining.local"
    Then the status code is 200
    And the user list does not include "admin"

  @M5-API-02
  Scenario: M5-API-02 Search by username or email
    And a new active client exists
    When the admin sends GET "/api/admin/users?search={CLIENT}"
    Then the status code is 200
    And only "{client}" is listed
    When the admin sends GET "/api/admin/users?search=QATRAINING&size=100"
    Then the status code is 200
    And every listed email contains "qatraining"

  @M5-API-03
  Scenario: M5-API-03 Filter by status
    And a new active client exists
    And the admin sends PATCH "/api/admin/users/{clientId}/deactivate"
    When the admin sends GET "/api/admin/users?status=INACTIVE&search={client}"
    Then the status code is 200
    And the user list includes "{client}"
    And every listed user has status "INACTIVE"
    When the admin sends GET "/api/admin/users?status=ACTIVE&search={client}"
    Then the user list does not include "{client}"
    When the admin sends GET "/api/admin/users?search={client}"
    Then the user list includes "{client}"

  @M5-API-10
  Scenario: M5-API-10 Users API without a token
    When the guest sends GET "/api/admin/users"
    Then the status code is 401
    And the message is "Authentication required"

  @M5-API-11
  Scenario: M5-API-11 Users API with a Client token
    And a new active client exists
    And the client is logged in
    When the client sends GET "/api/admin/users"
    Then the status code is 403
    And the message is "You do not have permission to access this resource"
