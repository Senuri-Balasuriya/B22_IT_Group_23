@api @M2
Feature: M2 category management API

  Background:
    Given the M2 admin is logged in
    And M2 main category "Indoor" and sub-category "Cactus" exist

  @M2-API-01
  Scenario: M2-API-01 Create a main category
    When the M2 admin creates main category "Main"
    Then the M2 status is 201
    And the M2 category message is "Category created successfully"
    And the M2 created category is returned

  @M2-API-02
  Scenario: M2-API-02 Create a sub-category
    When the M2 admin creates sub-category "Sub" under the M2 main category
    Then the M2 status is 201
    And the M2 category message is "Category created successfully"
    And the M2 created category has the M2 main category as parent

  @M2-API-03
  Scenario: M2-API-03 Create category without name
    When the M2 admin creates category without a name
    Then the M2 status is 400
    And the M2 category name error is "Category name is required"

  @M2-API-04
  Scenario: M2-API-04 Name shorter than 3 characters
    When the M2 admin sends category payload '{"name":"ab","parentId":null}'
    Then the M2 status is 400
    And the M2 category name error is "Category name must be between 3 and 10 characters"

  @M2-API-05
  Scenario: M2-API-05 Name longer than 10 characters
    When the M2 admin sends category payload '{"name":"Abcdefghijk","parentId":null}'
    Then the M2 status is 400
    And the M2 category name error is "Category name must be between 3 and 10 characters"

  @M2-API-06
  Scenario: M2-API-06 Name with exactly 10 characters is accepted
    When the M2 admin creates a unique category with a 10-character name
    Then the M2 status is 201
    And the M2 category message is "Category created successfully"

  @M2-API-07
  Scenario: M2-API-07 Duplicate name is case-insensitive
    When the M2 admin sends category payload '{"name":"{mainNameUpper}","parentId":null}'
    Then the M2 status is 409
    And the M2 category "name" error or message is "Category name already exists"

  @M2-API-08
  Scenario: M2-API-08 Same name under a different parent is allowed
    When the M2 admin creates the M2 sub-category name under an Outdoor category
    Then the M2 status is 201
    And the M2 category message is "Category created successfully"

  @M2-API-09
  Scenario: M2-API-09 Parent category does not exist
    When the M2 admin sends category payload '{"name":"Herbs","parentId":99999}'
    Then the M2 status is 404 or 400
    And the M2 category "parentId" error or message is "Parent category not found"

  @M2-API-10
  Scenario: M2-API-10 Parent must be a main category
    When the M2 admin sends category payload '{"name":"Tiny","parentId":SUB_ID}'
    Then the M2 status is 400
    And the M2 category "parentId" error or message is "Parent category must be a main category"

  @M2-API-11
  Scenario: M2-API-11 Category cannot be its own parent
    When the M2 admin updates the M2 main category with itself as parent
    Then the M2 status is 400
    And the M2 category "parentId" error or message is "A category cannot be its own parent"

  @M2-API-12
  Scenario: M2-API-12 Cannot delete main category with sub-category
    When the M2 admin deletes the M2 main category
    Then the M2 status is 409
    And the M2 category message contains "Category cannot be deleted because it has 1 sub-category"
    And the M2 main category still exists

  @M2-API-13
  Scenario: M2-API-13 Delete unused category
    Given an unused M2 category exists
    When the M2 admin deletes the unused category
    Then the M2 status is 200
    And the M2 category message is "Category deleted successfully"
    When the M2 admin gets the unused category
    Then the M2 category result is no longer found

  @M2-API-14
  Scenario: M2-API-14 Partial case-insensitive search
    When the M2 admin searches categories for "{searchQuery}"
    Then the M2 status is 200
    And the M2 category message is "Categories retrieved successfully"
    And the M2 category result includes "{searchName}"
    And the M2 category result does not include "{subName}"

  @M2-API-15
  Scenario: M2-API-15 Invalid page number
    When the M2 admin lists categories with page 0
    Then the M2 status is 400
    And the M2 category message is "Page must be 1 or greater"
