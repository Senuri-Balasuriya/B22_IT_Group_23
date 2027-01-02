@ui @M1
Feature: M1 Client Registration UI

  @M1-UI-01
  Scenario: M1-UI-01 Successful registration
    When a guest submits valid registration details
    Then the guest is redirected to the client login page
    And the registration message "Registration successful. Please log in." is displayed
    And the guest is not automatically logged in

  @M1-UI-02
  Scenario: M1-UI-02 Empty registration fields
    When a guest submits an empty registration form
    Then the registration required field messages are displayed

  @M1-UI-03
  Scenario: M1-UI-03 Invalid email
    When a guest submits registration with email "john@test"
    Then the registration message "Please enter a valid email address" is displayed

  @M1-UI-04
  Scenario: M1-UI-04 Invalid username characters
    When a guest submits registration with username "john-01"
    Then the registration message "Username can only contain letters, numbers and underscores" is displayed

  @M1-UI-05
  Scenario: M1-UI-05 Username too short
    When a guest submits registration with username "abc"
    Then the registration message "Username must be between 4 and 20 characters" is displayed

  @M1-UI-06
  Scenario: M1-UI-06 Password complexity
    When a guest submits registration with password "password1"
    Then the registration message "Password must contain at least one uppercase letter, one lowercase letter and one number" is displayed

  @M1-UI-07
  Scenario: M1-UI-07 Password mismatch
    When a guest submits registration with password "Pass1234" and confirmation "Pass5678"
    Then the registration message "Passwords do not match" is displayed

  @M1-UI-08
  Scenario: M1-UI-08 Duplicate username (case-insensitive)
    Given a controlled client account exists
    When a guest submits registration with the controlled username in upper case and a different email
    Then the registration message "Username is already taken" is displayed
    And no duplicate account is created

  @M1-UI-09
  Scenario: M1-UI-09 Duplicate email (case-insensitive)
    Given a controlled client account exists
    When a guest submits registration with the controlled email in upper case and a different username
    Then the registration message "Email is already registered" is displayed
    And no duplicate account is created

  @M1-UI-10
  Scenario: M1-UI-10 Deactivated username remains reserved
    Given a controlled client account exists
    And the controlled client account is deactivated
    When a guest submits registration with the controlled username and a different email
    Then the registration message "Username is already taken" is displayed

  @M1-UI-11
  Scenario: M1-UI-11 Logged-in client registration redirect
    Given a controlled client is logged in
    When the client navigates to the registration page
    Then the client is redirected to the client plants page

  @M1-UI-12
  Scenario: M1-UI-12 Password masking and login link
    Given the guest is on the registration page
    Then both registration password fields are masked
    When the guest clicks the registration login link
    Then the guest is redirected to the client login page
