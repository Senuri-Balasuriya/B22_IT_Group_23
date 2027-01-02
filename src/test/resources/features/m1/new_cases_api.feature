@api @M1 @new
Feature: M1 registration email length boundaries

  @M1-API-16
  Scenario: M1-API-16 Accept a 100-character email with a 64-character local part and reject 65
    When the guest submits registration with a 100-character email having 64 characters before "@"
    Then the status code is 201
    When the guest submits registration with a 100-character email having 65 characters before "@"
    Then the status code is 400
    And the message is "Validation failed"
