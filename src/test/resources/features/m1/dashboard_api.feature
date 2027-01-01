@api @M1
Feature: M1 Admin Dashboard API

  Background:
    Given the admin is logged in

  @M1-API-13
  Scenario: M1-API-13 Dashboard summary matches supporting lists
    When the admin requests the dashboard summary
    Then the dashboard summary matches the category plant sales and user lists
    And dashboard revenue is formatted with two decimal places
    And dashboard total clients equals active plus inactive clients
    And dashboard client counts exclude admins

  @M1-API-14
  Scenario: M1-API-14 Low stock calculation
    Given plants with quantities zero four and five exist
    When the admin requests the dashboard summary
    Then the dashboard low stock count increases by 2

  @M1-API-15
  Scenario: M1-API-15 A client cannot access the admin dashboard
    Given a new active client exists
    And the client is logged in
    When the client sends GET "/api/admin/dashboard/summary"
    Then the status code is 403
    And the message is "You do not have permission to access this resource."
