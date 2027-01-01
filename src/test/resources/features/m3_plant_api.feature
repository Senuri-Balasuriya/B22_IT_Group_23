@M3 @M3-API
Feature: M3 Plant Management API

  Background:
    Given Admin is authenticated via API
    And Main category "Indoor" and sub-category "Cactus" exist

  @M3-API-01
  Scenario: M3-API-01 Create plant with valid data
    When Admin sends POST plant with unique name "AloeValid", price "12.5", quantity "10" in sub-category
    Then API response status should be 201
    And API response message should be "Plant created successfully"
    And API response data price should be 12.50 and quantity should be 10

  @M3-API-02
  Scenario: M3-API-02 Create plant without name
    When Admin sends POST plant with raw body '{"price":10,"quantity":5,"categoryId":SUB_ID}'
    Then API response status should be 400
    And API field error "name" should be "Plant name is required"

  @M3-API-03 @M3-API-04 @M3-API-07 @M3-API-09 @M3-API-11 @M3-API-12
  Scenario Outline: <testId> Plant creation validation error
    When Admin sends POST plant with raw body '<payload>'
    Then API response status should be 400
    And API field error "<field>" should be "<expectedError>"

    Examples:
      | testId    | payload                                                                        | field    | expectedError                                  |
      | M3-API-03 | {"name":"ab","price":10,"quantity":5,"categoryId":SUB_ID}                      | name     | Plant name must be between 3 and 25 characters |
      | M3-API-04 | {"name":"ABCDEFGHIJKLMNOPQRSTUVWXYZ","price":10,"quantity":5,"categoryId":SUB_ID} | name  | Plant name must be between 3 and 25 characters |
      | M3-API-07 | {"name":"Rare Plant","price":10000.01,"quantity":5,"categoryId":SUB_ID}        | price    | Price cannot exceed 10000.00                   |
      | M3-API-09 | {"name":"Decimal Pl","price":10.505,"quantity":5,"categoryId":SUB_ID}          | price    | Price can have at most 2 decimal places        |
      | M3-API-11 | {"name":"Neg Qty","price":10,"quantity":-1,"categoryId":SUB_ID}                | quantity | Quantity cannot be negative                    |
      | M3-API-12 | {"name":"Dec Qty","price":10,"quantity":2.5,"categoryId":SUB_ID}               | quantity | Quantity must be a whole number                |

    @M3-API-06 @BUG-M3-02
    Examples:
      | testId    | payload                                                                        | field    | expectedError                                  |
      | M3-API-06 | {"name":"UNIQUE_ZERO","price":0,"quantity":5,"categoryId":SUB_ID}              | price    | Price must be greater than 0                   |

  @M3-API-05
  Scenario: M3-API-05 Duplicate plant name case-insensitive
    Given A plant exists with unique name "AloeDup" in sub-category
    When Admin sends POST plant with uppercase duplicate of last plant
    Then API response status should be 409
    And API field error "name" should be "Plant name already exists"

  @M3-API-08
  Scenario: M3-API-08 Price exactly 10000.00 is accepted
    When Admin sends POST plant with unique name "GoldMax", price "10000.00", quantity "1" in sub-category
    Then API response status should be 201
    And API response message should be "Plant created successfully"
    And API response data price should be 10000.00 and quantity should be 1

  @M3-API-10
  Scenario: M3-API-10 Price is not a number returns only price error
    When Admin sends POST plant with raw body '{"name":"Text Price","price":"abc","quantity":5,"categoryId":SUB_ID}'
    Then API response status should be 400
    And API field error "price" should be "Price must be a number"
    And API errors object should contain only 1 field error

  @M3-API-13
  Scenario: M3-API-13 Category is a main category
    When Admin sends POST plant with raw body '{"name":"Wrong Cat","price":10,"quantity":5,"categoryId":MAIN_ID}'
    Then API response status should be 400
    And API field error "categoryId" should be "Category must be a sub-category"

  @M3-API-14
  Scenario: M3-API-14 Update plant price 10.500 is saved as 10.50
    Given A plant exists with unique name "AloeUpd" in sub-category
    When Admin sends PUT to update last plant with price 10.500 and quantity 10
    Then API response status should be 200
    And API response message should be "Plant updated successfully"
    And API response data price should be 10.50 and quantity should be 10

  @M3-API-15
  Scenario: M3-API-15 Delete a plant that has sales records
    Given A plant exists with unique name "AloeSold" in sub-category
    And A sale of quantity 1 is created for the last plant
    When Admin sends DELETE for the last plant
    Then API response status should be 409
    And API response message should be "Plant cannot be deleted because it has sales records."
    And The last plant should still exist via API