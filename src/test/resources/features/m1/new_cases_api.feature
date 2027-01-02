@api @M1 @new
Feature: New M1 API test cases for reported bugs

  @M1-API-16 @BUG-M1-002
  Scenario: M1-API-16 Registration accepts a 100-character email with 65 characters before @
    When the guest submits registration with a 100-character email having 64 characters before "@"
    Then the status code is 201
    When the guest submits registration with a 100-character email having 65 characters before "@"
    Then the status code is 201
