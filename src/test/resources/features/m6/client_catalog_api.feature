@api @M6
Feature: Client public plant catalog API (M6)

  @M6-API-01
  Scenario: M6-API-01 Public catalog list as Guest
    Given at least 13 plants exist for M6 catalog
    When the guest sends GET "/api/client/public/plants"
    Then the status code is 200
    And the M6 catalog contains at most 12 plants
    And the M6 catalog plants are sorted by name ascending

  @M6-API-02
  Scenario: M6-API-02 Search catalog by partial case-insensitive name
    Given an M6 aloe test plant exists
    When the guest sends GET "/api/client/public/plants?search=ALOE"
    Then the status code is 200
    And every returned M6 plant name contains "aloe" ignoring case

  @M6-API-03
  Scenario: M6-API-03 Filter catalog by main category
    Given an Indoor main category exists with plants in two subcategories
    When the guest sends GET "/api/client/public/plants?categoryId={indoorCategoryId}&size=100"
    Then the status code is 200
    And only plants from Indoor subcategories are returned

  @M6-API-04
  Scenario: M6-API-04 Stock info for plant with quantity 0
    Given an M6 plant exists with stock 0 and price 10.00
    When the guest sends GET "/api/client/public/plants/{m6PlantId}"
    Then the status code is 200
    And the M6 public plant stock status is "Out of Stock"
    And the M6 exact stock quantity is not exposed

  @M6-API-05
  Scenario: M6-API-05 Stock info for plant with quantity 3
    Given an M6 plant exists with stock 3 and price 10.00
    When the guest sends GET "/api/client/public/plants/{m6PlantId}"
    Then the status code is 200
    And the M6 public plant stock status is "Only 3 left"
    And the M6 exact stock quantity 3 is exposed

  @M6-API-06
  Scenario: M6-API-06 Stock info for plant with quantity 10
    Given an M6 plant exists with stock 10 and price 10.00
    When the guest sends GET "/api/client/public/plants/{m6PlantId}"
    Then the status code is 200
    And the M6 public plant stock status is "In Stock"
    And the M6 exact stock quantity is not exposed

  @M6-API-07
  Scenario: M6-API-07 Invalid token on public API is treated as Guest
    When the guest sends GET "/api/client/public/plants" with invalid bearer token "abc123"
    Then the status code is 200
    And the M6 catalog contains at most 12 plants
    And the M6 response is handled as guest

  @M6-API-09
  Scenario: M6-API-09 Sort catalog by price descending
    Given at least 3 M6 plants exist with different prices
    When the guest sends GET "/api/client/public/plants?sortBy=price&sortDir=desc"
    Then the status code is 200
    And the M6 catalog plants are sorted by price descending

  @M6-API-14
  Scenario: M6-API-14 Catalog with page size above 100
    When the guest sends GET "/api/client/public/plants?size=101"
    Then the status code is 400
    And the message is "Size must be between 1 and 100"

  @M6-API-15
  Scenario: M6-API-15 Catalog with invalid sortDir
    When the guest sends GET "/api/client/public/plants?sortDir=up"
    Then the status code is 400
    And the message is "Invalid sortDir value. Allowed: asc, desc"
