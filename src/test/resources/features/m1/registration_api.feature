@api @M1
Feature: M1 Client Registration API

  @M1-API-01
  Scenario: M1-API-01 Successfully register a new client
    When the guest submits valid registration data
    Then the status code is 201
    And the response field "success" is true
    And the response field "data.role" is "CLIENT"
    And the response field "data.status" is "ACTIVE"
    And the response has no authentication token

  @M1-API-02
  Scenario: M1-API-02 Reject registration with empty fields
    When the guest submits registration fields "{}"
    Then the status code is 400
    And the response field "errors.fullName" is "Full name is required"
    And the response field "errors.email" is "Email is required"
    And the response field "errors.username" is "Username is required"
    And the response field "errors.password" is "Password is required"
    And the response field "errors.confirmPassword" is "Please confirm your password"

  @M1-API-03
  Scenario: M1-API-03 Reject invalid email
    When the guest submits registration with email "john@test"
    Then the status code is 400
    And the response field "errors.email" is "Please enter a valid email address"

  @M1-API-04
  Scenario: M1-API-04 Reject invalid username characters
    When the guest submits registration with username "john-01"
    Then the status code is 400
    And the response field "errors.username" is "Username can only contain letters, numbers and underscores"

  @M1-API-05
  Scenario: M1-API-05 Reject short username
    When the guest submits registration with username "abc"
    Then the status code is 400
    And the response field "errors.username" is "Username must be between 4 and 20 characters"

  @M1-API-06
  Scenario: M1-API-06 Reject weak password
    When the guest submits registration with password "password1"
    Then the status code is 400
    And the response field "errors.password" is "Password must contain at least one uppercase letter, one lowercase letter and one number"

  @M1-API-07
  Scenario: M1-API-07 Reject short password
    When the guest submits registration with password "Pass123"
    Then the status code is 400
    And the response field "errors.password" is "Password must be between 8 and 20 characters"

  @M1-API-08
  Scenario: M1-API-08 Reject password mismatch
    When the guest submits registration with password "Pass1234" and confirmation "Pass12345"
    Then the status code is 400
    And the response field "errors.confirmPassword" is "Passwords do not match"

  @M1-API-09
  Scenario: M1-API-09 Reject email longer than 100 characters
    When the guest submits registration with an email longer than 100 characters
    Then the status code is 400
    And the response field "errors.email" is "Email must not exceed 100 characters"

  @M1-API-10
  Scenario: M1-API-10 Reject duplicate username (case-insensitive)
    Given a controlled API client account exists
    When the guest submits registration with the controlled username in upper case and a different email
    Then the status code is 409
    And the error for "username" or message is "Username is already taken"

  @M1-API-11
  Scenario: M1-API-11 Reject duplicate email (case-insensitive)
    Given a controlled API client account exists
    When the guest submits registration with the controlled email in upper case and a different username
    Then the status code is 409
    And the error for "email" or message is "Email is already registered"

  @M1-API-12
  Scenario: M1-API-12 Reject role injection
    When the guest submits registration with role "ADMIN"
    Then the status code is 201
    And the created account has role "CLIENT"
    And the created account cannot obtain admin privileges
