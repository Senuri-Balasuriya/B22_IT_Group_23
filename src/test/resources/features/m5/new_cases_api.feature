@api @M5 @new
Feature: New M5 API test cases for reported bugs

  Background:
    Given the admin is logged in

  @M5-API-16 @BUG-M5-011
  Scenario: M5-API-16 A Client registered through the API can log in
    When a client registers through the API without extra headers
    Then the status code is 201
    When that client logs in
    Then the status code is 200
